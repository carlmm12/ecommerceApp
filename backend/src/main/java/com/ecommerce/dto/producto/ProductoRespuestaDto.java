package com.ecommerce.dto.producto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductoRespuestaDto(

        Long id,
        String codigo,
        String nombre,
        String descripcion,
        String categoria,
        BigDecimal precio,
        boolean activo,
        Instant fechaCreacion

) {
}