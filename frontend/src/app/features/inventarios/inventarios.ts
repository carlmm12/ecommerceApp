import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';

import { InventarioService } from '../../core/services/inventario.service';
import { Inventario } from '../../core/models/inventario.model';

@Component({
    selector: 'app-inventarios',
    imports: [FormsModule],
    templateUrl: './inventarios.html',
    styleUrl: './inventarios.scss'
})
export class Inventarios implements OnInit {

    private readonly inventarioService = inject(InventarioService);

    readonly inventarios = signal<Inventario[]>([]);
    readonly error = signal('');
    readonly mensaje = signal('');
    readonly guardando = signal(false);

    seleccionado: Inventario | null = null;

    cantidad = 0;

    ngOnInit(): void {
        this.consultarTodos();
    }

    consultarTodos(): void {

        this.inventarioService.consultarTodos().subscribe({
            next: datos => this.inventarios.set(datos),
            error: err => this.error.set(
                err.error?.mensaje || 'Error al consultar inventarios'
            )
        });
    }

    editar(inventario: Inventario): void {

        this.seleccionado = inventario;
        this.cantidad = inventario.cantidad;
    }

    guardar(): void {

        if (!this.seleccionado || this.guardando()) {
            return;
        }

        this.error.set('');
        this.mensaje.set('');
        this.guardando.set(true);

        this.inventarioService.actualizar(
            this.seleccionado.productoId,
            { cantidad: this.cantidad }
        ).pipe(
            finalize(() => this.guardando.set(false))
        ).subscribe({
            next: () => {
                this.mensaje.set('Inventario actualizado correctamente');
                this.seleccionado = null;
                this.consultarTodos();
            },
            error: err => this.error.set(
                err.error?.mensaje || 'Error al actualizar inventario'
            )
        });
    }
}