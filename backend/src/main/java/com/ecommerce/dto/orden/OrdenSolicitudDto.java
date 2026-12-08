package com.ecommerce.dto.orden;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrdenSolicitudDto(

        boolean aleatoria,

        @Size(max = 100, message = "Demasiados productos en la orden")
        List<@NotNull @Valid DetalleOrdenSolicitudDto> detalles

) {
}