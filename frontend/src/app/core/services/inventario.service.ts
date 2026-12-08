import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';

import {
    Inventario,
    InventarioSolicitud
} from '../models/inventario.model';

@Injectable({
    providedIn: 'root'
})
export class InventarioService {

    private readonly http = inject(HttpClient);
    private readonly url = `${environment.apiUrl}/inventarios`;

    consultarTodos(): Observable<Inventario[]> {
        return this.http.get<Inventario[]>(this.url);
    }

    consultarPorProducto(
        productoId: number
    ): Observable<Inventario> {
        return this.http.get<Inventario>(
            `${this.url}/${productoId}`
        );
    }

    actualizar(
        productoId: number,
        dto: InventarioSolicitud
    ): Observable<Inventario> {
        return this.http.put<Inventario>(
            `${this.url}/${productoId}`,
            dto
        );
    }
}