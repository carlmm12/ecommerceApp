package com.ecommerce.dto.auditoria;

import java.time.Instant;

public record AuditoriaRespuestaDto(

        Long id,
        String usuario,
        String accion,
        String entidad,
        Long entidadId,
        String valorAnterior,
        String valorNuevo,
        Instant fechaCreacion

) {
}