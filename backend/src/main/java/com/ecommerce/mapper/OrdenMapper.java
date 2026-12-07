package com.ecommerce.mapper;

import com.ecommerce.dto.orden.OrdenRespuestaDto;
import com.ecommerce.dto.orden.DetalleOrdenRespuestaDto;
import com.ecommerce.entity.Orden;
import com.ecommerce.entity.DetalleOrden;

import java.util.List;

public final class OrdenMapper {

    private OrdenMapper() {
    }

    public static OrdenRespuestaDto convertirDto(
            Orden orden,
            List<DetalleOrden> detalles
    ) {
        return new OrdenRespuestaDto(
                orden.getId(),
                orden.getUsuario().getId(),
                orden.getSubtotal(),
                orden.getPorcentajeDescuento(),
                orden.getValorDescuento(),
                orden.getTotal(),
                orden.getEstado(),
                orden.isAleatoria(),
                orden.getFechaCreacion(),
                detalles.stream()
                        .map(OrdenMapper::convertirDetalleDto)
                        .toList()
        );
    }

    private static DetalleOrdenRespuestaDto convertirDetalleDto(
            DetalleOrden detalle
    ) {
        return new DetalleOrdenRespuestaDto(
                detalle.getId(),
                detalle.getProducto().getId(),
                detalle.getProducto().getNombre(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.calcularSubtotal()
        );
    }
}