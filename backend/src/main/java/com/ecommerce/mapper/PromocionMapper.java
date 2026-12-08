package com.ecommerce.mapper;

import com.ecommerce.dto.promocion.PromocionSolicitudDto;
import com.ecommerce.dto.promocion.PromocionRespuestaDto;
import com.ecommerce.entity.Promocion;

public final class PromocionMapper {

    private PromocionMapper() {
    }

    public static PromocionRespuestaDto convertirDto(
            Promocion promocion
    ) {
        return new PromocionRespuestaDto(
                promocion.getId(),
                promocion.getNombre(),
                promocion.getHoraInicio(),
                promocion.getHoraFin(),
                promocion.getDescuentoNormal(),
                promocion.getDescuentoAleatorio(),
                promocion.getDescuentoFrecuente(),
                promocion.getMinimoComprasFrecuente(),
                promocion.isActivo(),
                promocion.getFechaActualizacion()
        );
    }

    public static Promocion convertirEntidad(
            PromocionSolicitudDto dto
    ) {
        Promocion promocion = new Promocion();

        actualizarEntidad(promocion, dto);

        return promocion;
    }

    public static void actualizarEntidad(
            Promocion promocion,
            PromocionSolicitudDto dto
    ) {
        promocion.setNombre(dto.nombre());
        promocion.setHoraInicio(dto.horaInicio());
        promocion.setHoraFin(dto.horaFin());
        promocion.setDescuentoNormal(dto.descuentoNormal());
        promocion.setDescuentoAleatorio(dto.descuentoAleatorio());
        promocion.setDescuentoFrecuente(dto.descuentoFrecuente());
        promocion.setMinimoComprasFrecuente(dto.minimoComprasFrecuente());
        promocion.setActivo(dto.activo());
    }
}