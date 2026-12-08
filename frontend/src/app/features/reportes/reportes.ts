import { Component, inject, signal, OnInit } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { forkJoin, finalize } from 'rxjs';

import { ReporteService } from '../../core/services/reporte.service';

import {
    ReporteProductoActivo,
    ReporteProductoVendido,
    ReporteClienteFrecuente
} from '../../core/models/reporte.model';

@Component({
    selector: 'app-reportes',
    imports: [CurrencyPipe],
    templateUrl: './reportes.html',
    styleUrl: './reportes.scss'
})
export class Reportes implements OnInit {

    private readonly reporteService = inject(ReporteService);

    readonly productosActivos = signal<ReporteProductoActivo[]>([]);

    readonly productosVendidos = signal<ReporteProductoVendido[]>([]);

    readonly clientesFrecuentes = signal<ReporteClienteFrecuente[]>([]);

    readonly error = signal('');
    readonly cargando = signal(false);

    ngOnInit(): void {
        this.consultarReportes();
    }

    consultarReportes(): void {

        if (this.cargando()) {
            return;
        }

        this.error.set('');
        this.cargando.set(true);

        forkJoin({

            activos: this.reporteService.consultarProductosActivos(),

            vendidos: this.reporteService.consultarProductosMasVendidos(),

            clientes: this.reporteService.consultarClientesFrecuentes()

        }).pipe(
            finalize(() => this.cargando.set(false))
        ).subscribe({

            next: datos => {

                this.productosActivos.set(datos.activos);
                this.productosVendidos.set(datos.vendidos);
                this.clientesFrecuentes.set(datos.clientes);

            },

            error: err => {

                this.error.set(
                    err.error?.mensaje
                    || 'No fue posible consultar los reportes'
                );

            }

        });
    }
}