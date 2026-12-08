export interface Inventario {
    id: number;
    productoId: number;
    nombreProducto: string;
    cantidad: number;
    fechaActualizacion: string;
}

export interface InventarioSolicitud {
    cantidad: number;
}