import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';

import {
    Orden,
    OrdenSolicitud
} from '../models/orden.model';

@Injectable({
    providedIn: 'root'
})
export class OrdenService {

    private readonly http = inject(HttpClient);
    private readonly url = `${environment.apiUrl}/ordenes`;

    crear(dto: OrdenSolicitud): Observable<Orden> {
        return this.http.post<Orden>(this.url, dto);
    }

    consultarTodos(): Observable<Orden[]> {
        return this.http.get<Orden[]>(this.url);
    }

    consultarPorId(id: number): Observable<Orden> {
        return this.http.get<Orden>(`${this.url}/${id}`);
    }

    completar(id: number): Observable<Orden> {
        return this.http.patch<Orden>(
            `${this.url}/${id}/completar`,
            null
        );
    }

    cancelar(id: number): Observable<Orden> {
        return this.http.patch<Orden>(
            `${this.url}/${id}/cancelar`,
            null
        );
    }
}