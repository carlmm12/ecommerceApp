package com.ecommerce.mapper;

import com.ecommerce.dto.usuario.UsuarioRespuestaDto;
import com.ecommerce.entity.Usuario;

public final class UsuarioMapper {

    private UsuarioMapper() {
    }

    public static UsuarioRespuestaDto convertirDto(Usuario usuario) {

        return new UsuarioRespuestaDto(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol(),
                usuario.isActivo(),
                usuario.getFechaCreacion()
        );
    }
}