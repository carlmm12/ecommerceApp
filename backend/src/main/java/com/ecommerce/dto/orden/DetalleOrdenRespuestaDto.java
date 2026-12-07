package com.ecommerce.dto.orden;

import java.math.BigDecimal;

public record DetalleOrdenRespuestaDto(

        Long id,
        Long productoId,
        String nombreProducto,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal

) {
}