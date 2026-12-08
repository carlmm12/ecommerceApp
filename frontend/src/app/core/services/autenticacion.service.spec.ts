import { TestBed } from '@angular/core/testing';

import {
    provideHttpClient
} from '@angular/common/http';

import {
    provideHttpClientTesting,
    HttpTestingController
} from '@angular/common/http/testing';

import {
    AutenticacionService
} from './autenticacion.service';

import {
    LoginRespuesta
} from '../models/autenticacion.model';

import { environment } from '../../../environments/environment';

describe('AutenticacionService', () => {

    let servicio: AutenticacionService;
    let http: HttpTestingController;

    const respuesta: LoginRespuesta = {
        token: 'token-de-prueba',
        tipoToken: 'Bearer',
        expiraEn: 3600,
        usuario: {
            id: 1,
            nombre: 'Administrador',
            correo: 'admin@example.com',
            rol: 'ADMINISTRADOR',
            activo: true,
            fechaCreacion: '2026-12-08T10:00:00'
        }
    };

    beforeEach(() => {

        sessionStorage.clear();

        TestBed.configureTestingModule({
            providers: [
                provideHttpClient(),
                provideHttpClientTesting()
            ]
        });

        servicio = TestBed.inject(AutenticacionService);

        http = TestBed.inject(HttpTestingController);

    });

    afterEach(() => {

        http.verify();
        sessionStorage.clear();

    });

    function iniciarSesionPrueba(): void {

        servicio.iniciarSesion({
            correo: 'admin@example.com',
            contrasena: 'Prueba123'
        }).subscribe();

        const peticion = http.expectOne(
            `${environment.apiUrl}/auth/login`
        );

        expect(peticion.request.method).toBe('POST');

        peticion.flush(respuesta);

    }

    it('no debe estar autenticado inicialmente', () => {

        expect(
            servicio.estaAutenticado()
        ).toBe(false);

    });

    it('debe almacenar el token al iniciar sesion', () => {

        iniciarSesionPrueba();

        expect(servicio.obtenerToken()).toBe(
            'token-de-prueba'
        );

        expect(servicio.estaAutenticado()).toBe(true);

    });

    it('debe identificar correctamente el rol', () => {

        iniciarSesionPrueba();

        expect(
            servicio.tieneRol('ADMINISTRADOR')
        ).toBe(true);

        expect(
            servicio.tieneRol('CLIENTE')
        ).toBe(false);

    });

    it('debe eliminar la sesion al cerrar sesion', () => {

        iniciarSesionPrueba();

        servicio.cerrarSesion();

        expect(servicio.obtenerToken()).toBeNull();

        expect(servicio.usuario()).toBeNull();

        expect(servicio.estaAutenticado()).toBe(false);

    });

    it('debe rechazar una sesion expirada', () => {

        iniciarSesionPrueba();

        sessionStorage.setItem(
            'expiracion',
            String(Date.now() - 1000)
        );

        expect(servicio.estaAutenticado()).toBe(false);

    });

});