import { inject } from '@angular/core';

import {
    HttpInterceptorFn,
    HttpErrorResponse
} from '@angular/common/http';

import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { environment } from '../../../environments/environment';

import {
    AutenticacionService
} from '../services/autenticacion.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

    const autenticacion = inject(AutenticacionService);
    const router = inject(Router);

    const esApi = req.url.startsWith(
        `${environment.apiUrl}/`
    );

    if (!esApi) {
        return next(req);
    }

    const esPublica =
        req.url === `${environment.apiUrl}/auth/login`
        || req.url === `${environment.apiUrl}/auth/registro`;

    if (esPublica) {
        return next(req);
    }

    const token = autenticacion.obtenerToken();

    const peticion = token
        ? req.clone({
            setHeaders: {
                Authorization: `Bearer ${token}`
            }
        })
        : req;

    return next(peticion).pipe(

        catchError((error: HttpErrorResponse) => {

            if (error.status === 401) {

                autenticacion.cerrarSesion();

                router.navigate(['/login']);
            }

            return throwError(() => error);
        })
    );
};