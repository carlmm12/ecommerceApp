import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import {
    AutenticacionService
} from '../services/autenticacion.service';

export const authGuard: CanActivateFn = () => {

    const autenticacion = inject(AutenticacionService);
    const router = inject(Router);

    if (autenticacion.estaAutenticado()) {
        return true;
    }

    autenticacion.cerrarSesion();

    return router.createUrlTree(['/login']);
};