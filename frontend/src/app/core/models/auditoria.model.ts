export interface Auditoria {
    id: number;
    usuario: string;
    accion: string;
    entidad: string;
    entidadId: number | null;
    valorAnterior: string | null;
    valorNuevo: string | null;
    fechaCreacion: string;
}