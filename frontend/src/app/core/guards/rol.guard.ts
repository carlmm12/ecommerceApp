import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { Rol } from '../models/usuario.model';

import {
    AutenticacionService
} from '../services/autenticacion.service';

export const rolGuard: CanActivateFn = (route) => {

    const autenticacion = inject(AutenticacionService);
    const router = inject(Router);

    const roles = route.data['roles'] as Rol[];

    if (!autenticacion.estaAutenticado()) {
        return router.createUrlTree(['/login']);
    }

    const usuario = autenticacion.usuario();

    if (usuario && roles?.includes(usuario.rol)) {
        return true;
    }

    return router.createUrlTree(['/productos']);
};