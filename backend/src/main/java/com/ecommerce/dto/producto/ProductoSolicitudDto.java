package com.ecommerce.dto.producto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductoSolicitudDto(

        @NotBlank(message = "El codigo es obligatorio")
        @Size(max = 30)
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100)
        String nombre,

        @Size(max = 500)
        String descripcion,

        @NotBlank(message = "La categoria es obligatoria")
        @Size(max = 80)
        String categoria,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01")
        @Digits(integer = 17, fraction = 2)
        BigDecimal precio

) {
}