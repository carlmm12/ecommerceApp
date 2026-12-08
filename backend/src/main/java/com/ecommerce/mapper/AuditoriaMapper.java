package com.ecommerce.mapper;

import com.ecommerce.dto.auditoria.AuditoriaRespuestaDto;
import com.ecommerce.entity.Auditoria;

public final class AuditoriaMapper {

    private AuditoriaMapper() {
    }

    public static AuditoriaRespuestaDto convertirDto(
            Auditoria auditoria
    ) {
        return new AuditoriaRespuestaDto(
                auditoria.getId(),
                auditoria.getUsuario(),
                auditoria.getAccion(),
                auditoria.getEntidad(),
                auditoria.getEntidadId(),
                auditoria.getValorAnterior(),
                auditoria.getValorNuevo(),
                auditoria.getFechaCreacion()
        );
    }
}