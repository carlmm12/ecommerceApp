import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import {
    AutenticacionService
} from '../../../core/services/autenticacion.service';

@Component({
    selector: 'app-registro',
    imports: [FormsModule, RouterLink],
    templateUrl: './registro.html',
    styleUrl: './registro.scss'
})
export class Registro {

    private readonly autenticacion = inject(AutenticacionService);
    private readonly router = inject(Router);

    nombre = '';
    correo = '';
    contrasena = '';

    readonly error = signal('');
    readonly cargando = signal(false);

    registrar(): void {

        if (this.cargando()) {
            return;
        }

        this.error.set('');
        this.cargando.set(true);

        this.autenticacion.registrar({
            nombre: this.nombre,
            correo: this.correo,
            contrasena: this.contrasena
        }).pipe(
            finalize(() => this.cargando.set(false))
        ).subscribe({
            next: () => {
                this.router.navigate(['/login']);
            },
            error: err => {
                this.error.set(
                    err.error?.mensaje
                    || 'No fue posible registrar el usuario'
                );
            }
        });
    }
}