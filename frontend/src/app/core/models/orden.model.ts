export type EstadoOrden =
    'PENDIENTE' | 'COMPLETADA' | 'CANCELADA';

export interface DetalleOrdenSolicitud {
    productoId: number;
    cantidad: number;
}

export interface OrdenSolicitud {
    aleatoria: boolean;
    detalles: DetalleOrdenSolicitud[];
}

export interface DetalleOrden {
    id: number;
    productoId: number;
    nombreProducto: string;
    cantidad: number;
    precioUnitario: number;
    subtotal: number;
}

export interface Orden {
    id: number;
    usuarioId: number;
    subtotal: number;
    porcentajeDescuento: number;
    valorDescuento: number;
    total: number;
    estado: EstadoOrden;
    aleatoria: boolean;
    fechaCreacion: string;
    detalles: DetalleOrden[];
}