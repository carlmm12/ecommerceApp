package com.ecommerce.mapper;

import com.ecommerce.dto.producto.ProductoSolicitudDto;
import com.ecommerce.dto.producto.ProductoRespuestaDto;
import com.ecommerce.entity.Producto;

public final class ProductoMapper {

    private ProductoMapper() {
    }

    public static ProductoRespuestaDto convertirDto(Producto producto) {

        return new ProductoRespuestaDto(
                producto.getId(),
                producto.getCodigo(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getCategoria(),
                producto.getPrecio(),
                producto.isActivo(),
                producto.getFechaCreacion()
        );
    }

    public static Producto convertirEntidad(ProductoSolicitudDto dto) {

        Producto producto = new Producto();

        actualizarEntidad(producto, dto);

        return producto;
    }

    public static void actualizarEntidad(
            Producto producto,
            ProductoSolicitudDto dto
    ) {
        producto.setCodigo(dto.codigo());
        producto.setNombre(dto.nombre());
        producto.setDescripcion(dto.descripcion());
        producto.setCategoria(dto.categoria());
        producto.setPrecio(dto.precio());
    }
}