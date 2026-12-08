import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';

import {
    ReporteProductoActivo,
    ReporteProductoVendido,
    ReporteClienteFrecuente
} from '../models/reporte.model';

@Injectable({
    providedIn: 'root'
})
export class ReporteService {

    private readonly http = inject(HttpClient);
    private readonly url = `${environment.apiUrl}/reportes`;

    consultarProductosActivos(): Observable<ReporteProductoActivo[]> {
        return this.http.get<ReporteProductoActivo[]>(
            `${this.url}/productos-activos`
        );
    }

    consultarProductosMasVendidos(): Observable<ReporteProductoVendido[]> {
        return this.http.get<ReporteProductoVendido[]>(
            `${this.url}/productos-mas-vendidos`
        );
    }

    consultarClientesFrecuentes(): Observable<ReporteClienteFrecuente[]> {
        return this.http.get<ReporteClienteFrecuente[]>(
            `${this.url}/clientes-frecuentes`
        );
    }
}