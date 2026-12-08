import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import {
    AutenticacionService
} from '../../../core/services/autenticacion.service';

@Component({
    selector: 'app-login',
    imports: [FormsModule, RouterLink],
    templateUrl: './login.html',
    styleUrl: './login.scss'
})
export class Login {

    private readonly autenticacion = inject(AutenticacionService);
    private readonly router = inject(Router);

    correo = '';
    contrasena = '';

    readonly error = signal('');
    readonly cargando = signal(false);

    iniciarSesion(): void {

        if (this.cargando()) {
            return;
        }

        this.error.set('');
        this.cargando.set(true);

        this.autenticacion.iniciarSesion({
            correo: this.correo,
            contrasena: this.contrasena
        }).pipe(
            finalize(() => this.cargando.set(false))
        ).subscribe({
            next: () => {
                this.router.navigate(['/productos']);
            },
            error: err => {
                this.error.set(
                    err.error?.mensaje
                    || 'No fue posible iniciar sesion'
                );
            }
        });
    }
}