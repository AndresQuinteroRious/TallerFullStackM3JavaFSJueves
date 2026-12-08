import { Component, inject, signal } from '@angular/core';
import { OnInit } from '@angular/core';
import { pesos } from '../../core/formato';
import { ReportsService } from '../../services/reports.service';

@Component({
  selector: 'app-panel',
  templateUrl: './panel.html',
  styleUrl: './panel.css',
})
export class Panel implements OnInit {
  protected readonly servicio = inject(ReportsService);
  protected readonly pesos = pesos;

  protected readonly resumen = this.servicio.resumen;
  protected readonly cargando = this.servicio.cargando;
  protected readonly error = this.servicio.error;

  ngOnInit(): void {
    this.servicio.cargarResumen();
  }
}
