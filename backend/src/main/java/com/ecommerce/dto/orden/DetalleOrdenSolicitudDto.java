package com.ecommerce.dto.orden;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DetalleOrdenSolicitudDto(

        @NotNull(message = "El producto es obligatorio")
        @Positive
        Long productoId,

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a cero")
        Integer cantidad

) {
}