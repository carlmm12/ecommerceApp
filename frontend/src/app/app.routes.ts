import { Routes } from '@angular/router';

import { Login } from './features/autenticacion/login/login';
import { Registro } from './features/autenticacion/registro/registro';

import { Layout } from './shared/components/layout/layout';

import { Productos } from './features/productos/productos';
import { Inventarios } from './features/inventarios/inventarios';
import { Ordenes } from './features/ordenes/ordenes';
import { Usuarios } from './features/usuarios/usuarios';
import { Promociones } from './features/promociones/promociones';
import { Reportes } from './features/reportes/reportes';
import { Auditorias } from './features/auditorias/auditorias';

import { authGuard } from './core/guards/auth.guard';
import { rolGuard } from './core/guards/rol.guard';

export const routes: Routes = [

    {
        path: 'login',
        component: Login
    },
    {
        path: 'registro',
        component: Registro
    },
    {
        path: '',
        component: Layout,
        canActivate: [authGuard],
        canActivateChild: [authGuard],
        children: [
            {
                path: '',
                redirectTo: 'productos',
                pathMatch: 'full'
            },
            {
                path: 'productos',
                component: Productos
            },
            {
                path: 'ordenes',
                component: Ordenes
            },
            {
                path: 'inventarios',
                component: Inventarios,
                canActivate: [rolGuard],
                data: {
                    roles: ['ADMINISTRADOR']
                }
            },
            {
                path: 'usuarios',
                component: Usuarios,
                canActivate: [rolGuard],
                data: {
                    roles: ['ADMINISTRADOR']
                }
            },
            {
                path: 'promociones',
                component: Promociones,
                canActivate: [rolGuard],
                data: {
                    roles: ['ADMINISTRADOR']
                }
            },
            {
                path: 'reportes',
                component: Reportes,
                canActivate: [rolGuard],
                data: {
                    roles: ['ADMINISTRADOR']
                }
            },
            {
                path: 'auditorias',
                component: Auditorias,
                canActivate: [rolGuard],
                data: {
                    roles: ['ADMINISTRADOR']
                }
            }
        ]
    },
    {
        path: '**',
        redirectTo: 'login'
    }
];