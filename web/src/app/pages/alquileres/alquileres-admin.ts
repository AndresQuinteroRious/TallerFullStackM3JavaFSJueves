import { Component, inject, signal } from '@angular/core';
import { OnInit } from '@angular/core';
import { pesos } from '../../core/formato';
import { AlquileresService, Alquiler, EstadoAlquiler } from '../../services/alquileres.service';

@Component({
  selector: 'app-alquileres-admin',
  templateUrl: './alquileres-admin.html',
  styleUrl: './alquileres-admin.css',
})
export class AlquileresAdmin implements OnInit {
  protected readonly servicio = inject(AlquileresService);
  protected readonly pesos = pesos;

  protected readonly alquileres = this.servicio.alquileres;
  protected readonly cargando = this.servicio.cargando;
  protected readonly error = this.servicio.error;

  protected readonly filtroEstado = signal<string>('');

  ngOnInit(): void {
    this.cargarTodos();
  }

  protected cargarTodos(): void {
    this.servicio.cargarTodos(this.filtroEstado());
  }

  protected onFiltroChange(event: Event): void {
    const select = event.target as HTMLSelectElement;
    this.filtroEstado.set(select.value);
    this.cargarTodos();
  }

  protected entregar(alquiler: Alquiler): void {
    this.servicio.entregar(alquiler);
  }

  protected devolver(alquiler: Alquiler): void {
    this.servicio.devolver(alquiler);
  }

  protected puedeEntregar(alquiler: Alquiler): boolean {
    return alquiler.estado === 'RESERVADO';
  }

  protected puedeDevolver(alquiler: Alquiler): boolean {
    return alquiler.estado === 'ENTREGADO';
  }
}
