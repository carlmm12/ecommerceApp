package com.ecommerce.mapper;

import com.ecommerce.dto.inventario.InventarioRespuestaDto;
import com.ecommerce.entity.Inventario;

public final class InventarioMapper {

    private InventarioMapper() {
    }

    public static InventarioRespuestaDto convertirDto(
            Inventario inventario
    ) {
        return new InventarioRespuestaDto(
                inventario.getId(),
                inventario.getProducto().getId(),
                inventario.getProducto().getNombre(),
                inventario.getCantidad(),
                inventario.getFechaActualizacion()
        );
    }
}