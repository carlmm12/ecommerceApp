export interface PromocionSolicitud {
    nombre: string;
    horaInicio: string;
    horaFin: string;
    descuentoNormal: number;
    descuentoAleatorio: number;
    descuentoFrecuente: number;
    minimoComprasFrecuente: number;
    activo: boolean;
}

export interface Promocion extends PromocionSolicitud {
    id: number;
    fechaActualizacion: string;
}