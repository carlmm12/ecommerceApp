export interface Producto {
    id: number;
    codigo: string;
    nombre: string;
    descripcion: string | null;
    categoria: string;
    precio: number;
    activo: boolean;
    fechaCreacion: string;
}

export interface ProductoSolicitud {
    codigo: string;
    nombre: string;
    descripcion: string;
    categoria: string;
    precio: number;
}

export interface ProductoFiltro {
    nombre?: string;
    codigo?: string;
    categoria?: string;
    precioMinimo?: number;
    precioMaximo?: number;
    activo?: boolean;
}