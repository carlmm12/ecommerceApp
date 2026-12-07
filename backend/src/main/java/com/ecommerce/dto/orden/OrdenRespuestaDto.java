package com.ecommerce.dto.orden;

import com.ecommerce.entity.EstadoOrden;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrdenRespuestaDto(

        Long id,
        Long usuarioId,
        BigDecimal subtotal,
        BigDecimal porcentajeDescuento,
        BigDecimal valorDescuento,
        BigDecimal total,
        EstadoOrden estado,
        boolean aleatoria,
        Instant fechaCreacion,
        List<DetalleOrdenRespuestaDto> detalles

) {
}