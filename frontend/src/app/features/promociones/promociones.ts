import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';

import { PromocionService } from '../../core/services/promocion.service';

import {
    Promocion,
    PromocionSolicitud
} from '../../core/models/promocion.model';

@Component({
    selector: 'app-promociones',
    imports: [FormsModule],
    templateUrl: './promociones.html',
    styleUrl: './promociones.scss'
})
export class Promociones implements OnInit {

    private readonly promocionService = inject(PromocionService);

    readonly promociones = signal<Promocion[]>([]);
    readonly error = signal('');
    readonly mensaje = signal('');
    readonly guardando = signal(false);
    readonly mostrarFormulario = signal(false);

    promocionId: number | null = null;

    formulario: PromocionSolicitud = this.formularioVacio();

    ngOnInit(): void {
        this.consultarTodos();
    }

    consultarTodos(): void {

        this.promocionService.consultarTodos().subscribe({
            next: datos => this.promociones.set(datos),
            error: err => this.manejarError(err)
        });
    }

    nuevo(): void {

        this.promocionId = null;
        this.formulario = this.formularioVacio();
        this.mostrarFormulario.set(true);
    }

    editar(promocion: Promocion): void {

        this.promocionId = promocion.id;

        this.formulario = {
            nombre: promocion.nombre,
            horaInicio: promocion.horaInicio,
            horaFin: promocion.horaFin,
            descuentoNormal: promocion.descuentoNormal,
            descuentoAleatorio: promocion.descuentoAleatorio,
            descuentoFrecuente: promocion.descuentoFrecuente,
            minimoComprasFrecuente: promocion.minimoComprasFrecuente,
            activo: promocion.activo
        };

        this.mostrarFormulario.set(true);
    }

    guardar(): void {

        if (this.guardando()) {
            return;
        }

        this.error.set('');
        this.mensaje.set('');
        this.guardando.set(true);

        const peticion = this.promocionId === null
            ? this.promocionService.crear(this.formulario)
            : this.promocionService.actualizar(
                this.promocionId,
                this.formulario
            );

        peticion.pipe(
            finalize(() => this.guardando.set(false))
        ).subscribe({
            next: () => {
                this.mensaje.set('Promocion guardada correctamente');
                this.mostrarFormulario.set(false);
                this.consultarTodos();
            },
            error: err => this.manejarError(err)
        });
    }

    private formularioVacio(): PromocionSolicitud {

        return {
            nombre: '',
            horaInicio: '08:00:00',
            horaFin: '18:00:00',
            descuentoNormal: 10,
            descuentoAleatorio: 50,
            descuentoFrecuente: 5,
            minimoComprasFrecuente: 5,
            activo: false
        };
    }

    private manejarError(err: any): void {

        this.error.set(
            err.error?.mensaje
            || 'No fue posible guardar la promocion'
        );
    }
}