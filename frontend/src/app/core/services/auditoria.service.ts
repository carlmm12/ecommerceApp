import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { Auditoria } from '../models/auditoria.model';

@Injectable({
    providedIn: 'root'
})
export class AuditoriaService {

    private readonly http = inject(HttpClient);
    private readonly url = `${environment.apiUrl}/auditorias`;

    consultarTodos(): Observable<Auditoria[]> {
        return this.http.get<Auditoria[]>(this.url);
    }

    consultarPorEntidad(
        entidad: string,
        entidadId: number
    ): Observable<Auditoria[]> {
        return this.http.get<Auditoria[]>(
            `${this.url}/${encodeURIComponent(entidad)}/${entidadId}`
        );
    }
}