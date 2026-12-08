import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { finalize } from 'rxjs';

import { UsuarioService } from '../../core/services/usuario.service';
import { AutenticacionService } from '../../core/services/autenticacion.service';

import {
    Usuario,
    UsuarioRegistro
} from '../../core/models/usuario.model';

@Component({
    selector: 'app-usuarios',
    imports: [FormsModule, DatePipe],
    templateUrl: './usuarios.html',
    styleUrl: './usuarios.scss'
})
export class Usuarios implements OnInit {

    private readonly usuarioService = inject(UsuarioService);
    private readonly autenticacion = inject(AutenticacionService);

    readonly usuarios = signal<Usuario[]>([]);
    readonly error = signal('');
    readonly mensaje = signal('');
    readonly guardando = signal(false);
    readonly mostrarFormulario = signal(false);

    usuarioId: number | null = null;

    formulario: UsuarioRegistro = {
        nombre: '',
        correo: '',
        contrasena: ''
    };

    ngOnInit(): void {
        this.consultarTodos();
    }

    consultarTodos(): void {

        this.usuarioService.consultarTodos().subscribe({
            next: datos => this.usuarios.set(datos),
            error: err => this.manejarError(err)
        });
    }

    nuevo(): void {

        this.usuarioId = null;

        this.formulario = {
            nombre: '',
            correo: '',
            contrasena: ''
        };

        this.mostrarFormulario.set(true);
    }

    editar(usuario: Usuario): void {

        this.usuarioId = usuario.id;

        this.formulario = {
            nombre: usuario.nombre,
            correo: usuario.correo,
            contrasena: ''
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

        const peticion = this.usuarioId === null
            ? this.autenticacion.registrar(this.formulario)
            : this.usuarioService.actualizar(
                this.usuarioId,
                {
                    nombre: this.formulario.nombre,
                    correo: this.formulario.correo
                }
            );

        peticion.pipe(
            finalize(() => this.guardando.set(false))
        ).subscribe({
            next: () => {
                this.mensaje.set('Usuario guardado correctamente');
                this.mostrarFormulario.set(false);
                this.formulario.contrasena = '';
                this.consultarTodos();
            },
            error: err => this.manejarError(err)
        });
    }

    cambiarEstado(usuario: Usuario): void {

        this.error.set('');
        this.mensaje.set('');

        this.usuarioService.cambiarEstado(
            usuario.id,
            !usuario.activo
        ).subscribe({
            next: () => {
                this.mensaje.set('Estado actualizado correctamente');
                this.consultarTodos();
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