import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import { environment } from '../../../environments/environment';

import {
    LoginSolicitud,
    LoginRespuesta
} from '../models/autenticacion.model';

import {
    Usuario,
    UsuarioRegistro,
    Rol
} from '../models/usuario.model';

@Injectable({
    providedIn: 'root'
})
export class AutenticacionService {

    private readonly http = inject(HttpClient);
    private readonly url = `${environment.apiUrl}/auth`;

    private readonly usuarioActual = signal<Usuario | null>(
        this.recuperarUsuario()
    );

    readonly usuario = this.usuarioActual.asReadonly();

    iniciarSesion(dto: LoginSolicitud): Observable<LoginRespuesta> {

        return this.http.post<LoginRespuesta>(
            `${this.url}/login`,
            dto
        ).pipe(
            tap(respuesta => {
                sessionStorage.setItem('token', respuesta.token);

                sessionStorage.setItem(
                    'usuario',
                    JSON.stringify(respuesta.usuario)
                );

                sessionStorage.setItem(
                    'expiracion',
                    String(Date.now() + respuesta.expiraEn * 1000)
                );

                this.usuarioActual.set(respuesta.usuario);
            })
        );
    }

    registrar(dto: UsuarioRegistro): Observable<Usuario> {

        return this.http.post<Usuario>(
            `${this.url}/registro`,
            dto
        );
    }

    obtenerToken(): string | null {

        return sessionStorage.getItem('token');
    }

    estaAutenticado(): boolean {

        const token = this.obtenerToken();

        const expiracion = Number(
            sessionStorage.getItem('expiracion')
        );

        return !!token
            && expiracion > Date.now()
            && this.usuario() !== null;
    }

    tieneRol(rol: Rol): boolean {

        return this.estaAutenticado()
            && this.usuario()?.rol === rol;
    }

    cerrarSesion(): void {

        sessionStorage.removeItem('token');
        sessionStorage.removeItem('usuario');
        sessionStorage.removeItem('expiracion');

        this.usuarioActual.set(null);
    }

    private recuperarUsuario(): Usuario | null {

        const datos = sessionStorage.getItem('usuario');

        if (!datos) {
            return null;
        }

        try {
            return JSON.parse(datos) as Usuario;
        } catch {
            return null;
        }
    }
}