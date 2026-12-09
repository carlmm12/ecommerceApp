import { Injectable, signal, computed } from '@angular/core';

import {
    DetalleOrdenSolicitud
} from '../models/orden.model';

@Injectable({
    providedIn: 'root'
})
export class CarritoService {

    private readonly items = signal<DetalleOrdenSolicitud[]>([]);

    readonly productos = this.items.asReadonly();

    readonly cantidadTotal = computed(() =>
        this.items().reduce(
            (total, item) => total + item.cantidad, 0
        )
    );

    agregar(productoId: number, cantidad = 1): void {

        if (!Number.isInteger(cantidad) || cantidad <= 0) {
            return;
        }

        this.items.update(items => {

            const existente = items.find(
                item => item.productoId === productoId
            );

            if (existente) {

                return items.map(item =>
                    item.productoId === productoId
                        ? {
                            ...item,
                            cantidad: item.cantidad + cantidad
                        }
                        : item
                );
            }

            return [
                ...items,
                { productoId, cantidad }
            ];
        });
    }

    quitar(productoId: number): void {

        this.items.update(items =>
            items.filter(
                item => item.productoId !== productoId
            )
        );
    }

    cantidadProducto(productoId: number): number {

        return this.items().find(
            item => item.productoId === productoId
        )?.cantidad ?? 0;
    }

    limpiar(): void {
        this.items.set([]);
    }
}