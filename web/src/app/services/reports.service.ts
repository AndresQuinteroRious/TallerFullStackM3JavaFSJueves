import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../core/api';
import { mensajeDeError } from '../core/errores';

export interface Vencido {
  id: number;
  herramientaNombre: string;
  clienteNombre: string;
  estado: string;
  fechaInicio: string;
  fechaFin: string;
  dias: number;
  valorTotal: number;
  deposito: number;
  creadoEn: string;
}

export interface MasAlquilada {
  herramienta: string;
  alquileres: number;
}

export interface Resumen {
  ingresosMes: number;
  alquileresActivos: number;
  vencidos: Vencido[];
  masAlquiladas: MasAlquilada[];
}

@Injectable({ providedIn: 'root' })
export class ReportsService {
  private readonly http = inject(HttpClient);

  private readonly _resumen = signal<Resumen | null>(null);
  private readonly _cargando = signal(false);
  private readonly _error = signal<string | null>(null);

  readonly resumen = this._resumen.asReadonly();
  readonly cargando = this._cargando.asReadonly();
  readonly error = this._error.asReadonly();

  cargarResumen(): void {
    this._cargando.set(true);
    this._error.set(null);

    this.http.get<Resumen>(`${API_URL}/reports/resumen`).subscribe({
      next: (data) => {
        this._resumen.set(data);
        this._cargando.set(false);
      },
      error: (err) => {
        this._error.set(mensajeDeError(err));
        this._cargando.set(false);
      },
    });
  }
}
