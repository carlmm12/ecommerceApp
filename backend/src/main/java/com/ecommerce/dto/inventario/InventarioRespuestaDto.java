package com.ecommerce.dto.inventario;

import java.time.Instant;

public record InventarioRespuestaDto(

        Long id,
        Long productoId,
        String nombreProducto,
        Integer cantidad,
        Instant fechaActualizacion

) {
}