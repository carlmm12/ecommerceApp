package com.ecommerce.dto.autenticacion;

import com.ecommerce.dto.usuario.UsuarioRespuestaDto;

public record LoginRespuestaDto(

        String token,
        String tipoToken,
        long expiraEn,
        UsuarioRespuestaDto usuario

) {
}