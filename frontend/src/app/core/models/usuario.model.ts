export type Rol = 'ADMINISTRADOR' | 'CLIENTE';

export interface Usuario {
    id: number;
    nombre: string;
    correo: string;
    rol: Rol;
    activo: boolean;
    fechaCreacion: string;
}

export interface UsuarioRegistro {
    nombre: string;
    correo: string;
    contrasena: string;
}

export interface UsuarioActualizacion {
    nombre: string;
    correo: string;
}