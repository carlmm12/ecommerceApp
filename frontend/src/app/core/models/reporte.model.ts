export interface ReporteProductoActivo {
    id: number;
    codigo: string;
    nombre: string;
    descripcion: string | null;
    categoria: string;
    precio: number;
    cantidad: number;
    fecha_creacion: string;
}

export interface ReporteProductoVendido {
    id: number;
    codigo: string;
    nombre: string;
    categoria: string;
    unidades_vendidas: number;
    valor_ventas: number;
}

export interface ReporteClienteFrecuente {
    id: number;
    nombre: string;
    correo: string;
    total_compras: number;
    total_gastado: number;
}