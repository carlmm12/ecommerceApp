package com.ecommerce.dto.promocion;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;

public record PromocionRespuestaDto(

        Long id,
        String nombre,
        LocalTime horaInicio,
        LocalTime horaFin,
        BigDecimal descuentoNormal,
        BigDecimal descuentoAleatorio,
        BigDecimal descuentoFrecuente,
        Integer minimoComprasFrecuente,
        boolean activo,
        Instant fechaActualizacion

) {
}