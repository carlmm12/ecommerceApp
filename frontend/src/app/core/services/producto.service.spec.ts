import { TestBed } from '@angular/core/testing';

import {
    provideHttpClient
} from '@angular/common/http';

import {
    provideHttpClientTesting,
    HttpTestingController
} from '@angular/common/http/testing';

import { ProductoService } from './producto.service';

import { environment } from '../../../environments/environment';

describe('ProductoService', () => {

    let servicio: ProductoService;
    let http: HttpTestingController;

    const url = `${environment.apiUrl}/productos`;

    beforeEach(() => {

        TestBed.configureTestingModule({
            providers: [
                provideHttpClient(),
                provideHttpClientTesting()
            ]
        });

        servicio = TestBed.inject(ProductoService);
        http = TestBed.inject(HttpTestingController);

    });

    afterEach(() => {
        http.verify();
    });

    it('debe consultar todos los productos', () => {

        servicio.consultarTodos().subscribe(datos => {
            expect(datos.length).toBe(0);
        });

        const peticion = http.expectOne(url);

        expect(peticion.request.method).toBe('GET');

        peticion.flush([]);

    });

    it('debe crear un producto mediante POST', () => {

        const producto = {
            codigo: 'TEST001',
            nombre: 'Monitor',
            descripcion: 'Producto de prueba',
            categoria: 'Tecnologia',
            precio: 500000
        };

        servicio.crear(producto).subscribe();

        const peticion = http.expectOne(url);

        expect(peticion.request.method).toBe('POST');
        expect(peticion.request.body).toEqual(producto);

        peticion.flush({
            id: 1,
            ...producto,
            activo: true,
            fechaCreacion: '2026-12-08T10:00:00'
        });

    });

    it('debe buscar productos mediante filtros', () => {

        servicio.buscar({
            nombre: 'Monitor',
            activo: true
        }).subscribe();

        const peticion = http.expectOne(req =>
            req.url === `${url}/buscar`
        );

        expect(peticion.request.method).toBe('GET');

        expect(
            peticion.request.params.get('nombre')
        ).toBe('Monitor');

        expect(
            peticion.request.params.get('activo')
        ).toBe('true');

        peticion.flush([]);

    });

    it('debe cambiar el estado mediante PATCH', () => {

        servicio.cambiarEstado(1, false).subscribe();

        const peticion = http.expectOne(req =>
            req.url === `${url}/1/estado`
        );

        expect(peticion.request.method).toBe('PATCH');

        expect(
            peticion.request.params.get('activo')
        ).toBe('false');

        peticion.flush({
            id: 1,
            activo: false
        });

    });

});