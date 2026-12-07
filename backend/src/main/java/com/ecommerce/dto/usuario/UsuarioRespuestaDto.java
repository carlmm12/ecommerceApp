package com.ecommerce.dto.usuario;

import com.ecommerce.entity.Rol;

import java.time.Instant;

public record UsuarioRespuestaDto(

        Long id,
        String nombre,
        String correo,
        Rol rol,
        boolean activo,
        Instant fechaCreacion

) {
}