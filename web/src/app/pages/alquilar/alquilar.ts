import { Component, inject, input, signal, ElementRef, ViewChild } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { pesos } from '../../core/formato';
import { validarAlquiler, calcularDias } from '../../core/validaciones';
import { HerramientasService, Herramienta } from '../../services/herramientas.service';
import { AlquileresService, CrearAlquilerRequest } from '../../services/alquileres.service';

@Component({
  selector: 'app-alquilar',
  imports: [FormsModule],
  templateUrl: './alquilar.html',
  styleUrl: './alquilar.css',
})
export class Alquilar {
  protected readonly id = input.required<string>();
  protected readonly router = inject(Router);
  protected readonly herramientasService = inject(HerramientasService);
  protected readonly alquileresService = inject(AlquileresService);
  protected readonly pesos = pesos;

  @ViewChild('fechaInicio') fechaInicioInput!: ElementRef<HTMLInputElement>;
  @ViewChild('fechaFin') fechaFinInput!: ElementRef<HTMLInputElement>;

  protected readonly herramienta = signal<Herramienta | null>(null);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly erroresFormulario = signal<string[]>([]);
  protected readonly resumenValor = signal<string>('');

  ngOnInit(): void {
    const idNum = parseInt(this.id(), 10);
    this.cargando.set(true);

    this.herramientasService.obtener(idNum).subscribe({
      next: (herramienta) => {
        this.herramienta.set(herramienta);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set('No se pudo cargar la herramienta');
        this.cargando.set(false);
      },
    });
  }

  protected actualizarResumen(): void {
    const fechaInicio = this.fechaInicioInput?.nativeElement?.value;
    const fechaFin = this.fechaFinInput?.nativeElement?.value;

    if (fechaInicio && fechaFin) {
      const dias = calcularDias(fechaInicio, fechaFin);
      const herramienta = this.herramienta();
      if (herramienta && dias > 0) {
        const valorTotal = dias * herramienta.precioDia;
        this.resumenValor.set(`${dias} días · $ ${this.pesos(valorTotal)}`);
      } else {
        this.resumenValor.set('');
      }
    } else {
      this.resumenValor.set('');
    }
  }

  protected onSubmit(event: Event): void {
    event.preventDefault();
    const form = event.target as HTMLFormElement;
    const formData = new FormData(form);

    const fechaInicio = formData.get('fechaInicio') as string;
    const fechaFin = formData.get('fechaFin') as string;

    const hoy = new Date().toISOString().split('T')[0];
    const errores = validarAlquiler({ fechaInicio, fechaFin }, hoy);

    if (errores.length > 0) {
      this.erroresFormulario.set(errores);
      this.error.set(null);
      return;
    }

    this.erroresFormulario.set([]);

    const idNum = parseInt(this.id(), 10);
    const datos: CrearAlquilerRequest = {
      herramientaId: idNum,
      fechaInicio,
      fechaFin,
    };

    this.alquileresService.crear(datos).subscribe({
      next: () => {
        this.router.navigate(['/mis-alquileres']);
      },
      error: (err: any) => {
        const mensaje = err.error?.mensaje || err.message || 'Error al crear el alquiler';
        this.error.set(mensaje);
      },
    });
  }
}
