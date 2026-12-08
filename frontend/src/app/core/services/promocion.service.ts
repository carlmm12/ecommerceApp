import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';

import {
    Promocion,
    PromocionSolicitud
} from '../models/promocion.model';

@Injectable({
    providedIn: 'root'
})
export class PromocionService {

    private readonly http = inject(HttpClient);
    private readonly url = `${environment.apiUrl}/promociones`;

    consultarTodos(): Observable<Promocion[]> {
        return this.http.get<Promocion[]>(this.url);
    }

    consultarPorId(id: number): Observable<Promocion> {
        return this.http.get<Promocion>(`${this.url}/${id}`);
    }

    crear(dto: PromocionSolicitud): Observable<Promocion> {
        return this.http.post<Promocion>(this.url, dto);
    }

    actualizar(
        id: number,
        dto: PromocionSolicitud
    ): Observable<Promocion> {
        return this.http.put<Promocion>(
            `${this.url}/${id}`,
            dto
        );
    }
}