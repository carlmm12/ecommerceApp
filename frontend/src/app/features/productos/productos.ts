import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CurrencyPipe } from '@angular/common';
import { finalize } from 'rxjs';

import { ProductoService } from '../../core/services/producto.service';
import { AutenticacionService } from '../../core/services/autenticacion.service';
import { CarritoService } from '../../core/services/carrito.service';

import {
    Producto,
    ProductoSolicitud,
    ProductoFiltro
} from '../../core/models/producto.model';

@Component({
    selector: 'app-productos',
    imports: [FormsModule, CurrencyPipe],
    templateUrl: './productos.html',
    styleUrl: './productos.scss'
})
export class Productos implements OnInit {

    private readonly productoService = inject(ProductoService);

    readonly autenticacion = inject(AutenticacionService);

    readonly productos = signal<Producto[]>([]);
    readonly error = signal('');
    readonly mensaje = signal('');
    readonly mostrarFormulario = signal(false);
    readonly guardando = signal(false);
    readonly carritoService = inject(CarritoService);

    filtro: ProductoFiltro = {};

    productoId: number | null = null;

    formulario: ProductoSolicitud = this.formularioVacio();

    ngOnInit(): void {
        this.consultarTodos();
    }

    consultarTodos(): void {

        this.productoService.consultarTodos().subscribe({
            next: datos => this.productos.set(datos),
            error: err => this.manejarError(err)
        });
    }

    buscar(): void {

        this.error.set('');

        this.productoService.buscar(this.filtro).subscribe({
            next: datos => this.productos.set(datos),
            error: err => this.manejarError(err)
        });
    }

    limpiarFiltros(): void {

        this.filtro = {};
        this.consultarTodos();
    }

    nuevo(): void {

        this.productoId = null;
        this.formulario = this.formularioVacio();
        this.mostrarFormulario.set(true);
    }

    editar(producto: Producto): void {

        this.productoId = producto.id;

        this.formulario = {
            codigo: producto.codigo,
            nombre: producto.nombre,
            descripcion: producto.descripcion ?? '',
            categoria: producto.categoria,
            precio: producto.precio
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

        const peticion = this.productoId === null
            ? this.productoService.crear(this.formulario)
            : this.productoService.actualizar(
                this.productoId,
                this.formulario
            );

        peticion.pipe(
            finalize(() => this.guardando.set(false))
        ).subscribe({
            next: () => {
                this.mensaje.set('Producto guardado correctamente');
                this.mostrarFormulario.set(false);
                this.buscar();
            },
            error: err => this.manejarError(err)
        });
    }

    cambiarEstado(producto: Producto): void {

        this.productoService.cambiarEstado(
            producto.id,
            !producto.activo
        ).subscribe({
            next: () => {
                this.mensaje.set('Estado actualizado correctamente');
                this.buscar();
            },
            error: err => this.manejarError(err)
        });
    }

    private formularioVacio(): ProductoSolicitud {

        return {
            codigo: '',
            nombre: '',
            descripcion: '',
            categoria: '',
            precio: 0
        };
    }

    private manejarError(err: any): void {

        this.error.set(
            err.error?.mensaje || 'No fue posible realizar la operacion'
        );
    }
}