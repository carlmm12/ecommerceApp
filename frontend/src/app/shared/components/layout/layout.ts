import { Component, inject } from '@angular/core';

import {
    Router,
    RouterLink,
    RouterLinkActive,
    RouterOutlet
} from '@angular/router';

import {
    AutenticacionService
} from '../../../core/services/autenticacion.service';

import { CarritoService } from '../../../core/services/carrito.service';

@Component({
    selector: 'app-layout',
    imports: [
        RouterLink,
        RouterLinkActive,
        RouterOutlet
    ],
    templateUrl: './layout.html',
    styleUrl: './layout.scss'
})
export class Layout {

    readonly autenticacion = inject(AutenticacionService);

    private readonly router = inject(Router);
    readonly carritoService = inject(CarritoService);

    cerrarSesion(): void {

    this.carritoService.limpiar();

    this.autenticacion.cerrarSesion();

    this.router.navigate(['/login']);
}
}