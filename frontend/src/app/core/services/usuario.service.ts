import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';

import {
    Usuario,
    UsuarioActualizacion
} from '../models/usuario.model';

@Injectable({
    providedIn: 'root'
})
export class UsuarioService {

    private readonly http = inject(HttpClient);
    private readonly url = `${environment.apiUrl}/usuarios`;

    consultarTodos(): Observable<Usuario[]> {
        return this.http.get<Usuario[]>(this.url);
    }

    consultarPorId(id: number): Observable<Usuario> {
        return this.http.get<Usuario>(`${this.url}/${id}`);
    }

    actualizar(
        id: number,
        dto: UsuarioActualizacion
    ): Observable<Usuario> {
        return this.http.put<Usuario>(`${this.url}/${id}`, dto);
    }

    cambiarEstado(
        id: number,
        activo: boolean
    ): Observable<Usuario> {
        return this.http.patch<Usuario>(
            `${this.url}/${id}/estado`,
            null,
            { params: { activo } }
        );
    }
}