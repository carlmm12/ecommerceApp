import { Usuario } from './usuario.model';

export interface LoginSolicitud {
    correo: string;
    contrasena: string;
}

export interface LoginRespuesta {
    token: string;
    tipoToken: string;
    expiraEn: number;
    usuario: Usuario;
}