import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';

import {
    Producto,
    ProductoSolicitud,
    ProductoFiltro
} from '../models/producto.model';

@Injectable({
    providedIn: 'root'
})
export class ProductoService {

    private readonly http = inject(HttpClient);
    private readonly url = `${environment.apiUrl}/productos`;

    consultarTodos(): Observable<Producto[]> {
        return this.http.get<Producto[]>(this.url);
    }

    consultarPorId(id: number): Observable<Producto> {
        return this.http.get<Producto>(`${this.url}/${id}`);
    }

    crear(dto: ProductoSolicitud): Observable<Producto> {
        return this.http.post<Producto>(this.url, dto);
    }

    actualizar(
        id: number,
        dto: ProductoSolicitud
    ): Observable<Producto> {
        return this.http.put<Producto>(`${this.url}/${id}`, dto);
    }

    cambiarEstado(
        id: number,
        activo: boolean
    ): Observable<Producto> {
        return this.http.patch<Producto>(
            `${this.url}/${id}/estado`,
            null,
            { params: { activo } }
        );
    }

    buscar(filtro: ProductoFiltro): Observable<Producto[]> {

        let params = new HttpParams();

        Object.entries(filtro).forEach(([clave, valor]) => {
            if (valor !== null && valor !== undefined && valor !== '') {
                params = params.set(clave, String(valor));
            }
        });

        return this.http.get<Producto[]>(
            `${this.url}/buscar`,
            { params }
        );
    }
}