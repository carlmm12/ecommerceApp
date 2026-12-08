import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { Observable, finalize } from 'rxjs';

import { OrdenService } from '../../core/services/orden.service';
import { ProductoService } from '../../core/services/producto.service';
import { AutenticacionService } from '../../core/services/autenticacion.service';

import { Producto } from '../../core/models/producto.model';

import {
    Orden,
    OrdenSolicitud,
    DetalleOrdenSolicitud
} from '../../core/models/orden.model';

@Component({
    selector: 'app-ordenes',
    imports: [FormsModule, CurrencyPipe, DatePipe],
    templateUrl: './ordenes.html',
    styleUrl: './ordenes.scss'
})
export class Ordenes implements OnInit {

    private readonly ordenService = inject(OrdenService);
    private readonly productoService = inject(ProductoService);

    readonly autenticacion = inject(AutenticacionService);

    readonly ordenes = signal<Orden[]>([]);
    readonly productos = signal<Producto[]>([]);
    readonly carrito = signal<DetalleOrdenSolicitud[]>([]);

    readonly error = signal('');
    readonly mensaje = signal('');
    readonly procesando = signal(false);

    readonly ordenSeleccionada = signal<Orden | null>(null);

    productoId: number | null = null;
    cantidad = 1;

    ngOnInit(): void {

        this.consultarOrdenes();

        if (this.autenticacion.tieneRol('CLIENTE')) {
            this.consultarProductos();
        }
    }

    consultarOrdenes(): void {

        this.ordenService.consultarTodos().subscribe({
            next: datos => this.ordenes.set(datos),
            error: err => this.manejarError(err)
        });
    }

    consultarProductos(): void {

        this.productoService.consultarTodos().subscribe({
            next: datos => this.productos.set(datos),
            error: err => this.manejarError(err)
        });
    }

    agregarProducto(): void {

        if (this.procesando()) {
            return;
        }

        if (this.productoId === null
            || !Number.isInteger(this.cantidad)
            || this.cantidad <= 0) {

            this.error.set('Selecciona un producto y una cantidad valida');
            return;
        }

        const productoId = this.productoId;

        const existente = this.carrito().find(
            item => item.productoId === productoId
        );

        if (existente) {

            this.carrito.update(items =>
                items.map(item =>
                    item.productoId === productoId
                        ? {
                            ...item,
                            cantidad: item.cantidad + this.cantidad
                        }
                        : item
                )
            );

        } else {

            this.carrito.update(items => [
                ...items,
                {
                    productoId,
                    cantidad: this.cantidad
                }
            ]);
        }

        this.productoId = null;
        this.cantidad = 1;
        this.error.set('');
    }

    quitarProducto(productoId: number): void {

        this.carrito.update(items =>
            items.filter(item => item.productoId !== productoId)
        );
    }

    obtenerProducto(productoId: number): Producto | undefined {

        return this.productos().find(
            producto => producto.id === productoId
        );
    }

    calcularSubtotal(): number {

        return this.carrito().reduce((total, item) => {

            const precio =
                this.obtenerProducto(item.productoId)?.precio ?? 0;

            return total + precio * item.cantidad;

        }, 0);
    }

    crearOrden(aleatoria: boolean): void {

        if (this.procesando()) {
            return;
        }

        if (!aleatoria && this.carrito().length === 0) {
            this.error.set('Agrega al menos un producto');
            return;
        }

        const dto: OrdenSolicitud = {
            aleatoria,
            detalles: aleatoria ? [] : this.carrito()
        };

        this.error.set('');
        this.mensaje.set('');
        this.procesando.set(true);

        this.ordenService.crear(dto).pipe(
            finalize(() => this.procesando.set(false))
        ).subscribe({
            next: orden => {
                if (!aleatoria) {
                    this.carrito.set([]);
                }

                this.ordenSeleccionada.set(orden);
                this.mensaje.set('Orden creada correctamente');
                this.consultarOrdenes();
            },
            error: err => this.manejarError(err)
        });
    }

    verDetalle(orden: Orden): void {

        this.ordenSeleccionada.set(orden);
    }

    completar(orden: Orden): void {

        if (!this.autenticacion.tieneRol('ADMINISTRADOR')
            || this.procesando()) {
            return;
        }

        this.procesarOrden(
            this.ordenService.completar(orden.id),
            'Orden completada correctamente'
        );
    }

    cancelar(orden: Orden): void {

        if (this.procesando()) {
            return;
        }

        if (!window.confirm('Deseas cancelar esta orden?')) {
            return;
        }

        this.procesarOrden(
            this.ordenService.cancelar(orden.id),
            'Orden cancelada correctamente'
        );
    }

    private procesarOrden(
        peticion: Observable<Orden>,
        mensaje: string
    ): void {

        this.error.set('');
        this.mensaje.set('');
        this.procesando.set(true);

        peticion.pipe(
            finalize(() => this.procesando.set(false))
        ).subscribe({
            next: orden => {
                this.mensaje.set(mensaje);
                this.ordenSeleccionada.set(orden);
                this.consultarOrdenes();
            },
            error: err => this.manejarError(err)
        });
    }

    private manejarError(err: any): void {

        this.error.set(
            err.error?.mensaje
            || 'No fue posible realizar la operacion'
        );
    }
}