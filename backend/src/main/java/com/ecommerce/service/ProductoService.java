package com.ecommerce.service;

import com.ecommerce.dto.producto.ProductoSolicitudDto;
import com.ecommerce.dto.producto.ProductoRespuestaDto;
import com.ecommerce.entity.Producto;
import com.ecommerce.entity.Inventario;
import com.ecommerce.exception.ConflictoException;
import com.ecommerce.exception.RecursoNoEncontradoException;
import com.ecommerce.exception.ReglaNegocioException;
import com.ecommerce.mapper.ProductoMapper;
import com.ecommerce.repository.ProductoRepository;
import com.ecommerce.repository.InventarioRepository;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;
    private final AuditoriaService auditoriaService;

    @Transactional
    public ProductoRespuestaDto crear(
            ProductoSolicitudDto dto,
            String responsable
    ) {
        String codigo = normalizarCodigo(dto.codigo());

        if (productoRepository.existsByCodigo(codigo)) {
            throw new ConflictoException(
                    "El codigo del producto ya existe"
            );
        }

        Producto producto = ProductoMapper.convertirEntidad(dto);

        producto.setCodigo(codigo);

        productoRepository.save(producto);

        Inventario inventario = new Inventario();

        inventario.setProducto(producto);
        inventario.setCantidad(0);

        inventarioRepository.save(inventario);

        auditoriaService.registrar(
                responsable,
                "CREAR",
                "PRODUCTO",
                producto.getId(),
                null,
                obtenerResumen(producto)
        );

        return ProductoMapper.convertirDto(producto);
    }

    @Transactional(readOnly = true)
    public List<ProductoRespuestaDto> consultarTodos() {

        return productoRepository.findAll()
                .stream()
                .map(ProductoMapper::convertirDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductoRespuestaDto consultarPorId(Long id) {

        return ProductoMapper.convertirDto(buscarProducto(id));
    }

    @Transactional
    public ProductoRespuestaDto actualizar(
            Long id,
            ProductoSolicitudDto dto,
            String responsable
    ) {
        Producto producto = buscarProducto(id);

        String codigo = normalizarCodigo(dto.codigo());

        if (!producto.getCodigo().equals(codigo)
                && productoRepository.existsByCodigo(codigo)) {

            throw new ConflictoException(
                    "El codigo del producto ya existe"
            );
        }

        String valorAnterior = obtenerResumen(producto);

        ProductoMapper.actualizarEntidad(producto, dto);

        producto.setCodigo(codigo);

        productoRepository.save(producto);

        auditoriaService.registrar(
                responsable,
                "ACTUALIZAR",
                "PRODUCTO",
                producto.getId(),
                valorAnterior,
                obtenerResumen(producto)
        );

        return ProductoMapper.convertirDto(producto);
    }

    @Transactional
    public ProductoRespuestaDto cambiarEstado(
            Long id,
            boolean activo,
            String responsable
    ) {
        Producto producto = buscarProducto(id);

        if (producto.isActivo() == activo) {
            return ProductoMapper.convertirDto(producto);
        }

        String valorAnterior = obtenerResumen(producto);

        producto.setActivo(activo);

        productoRepository.save(producto);

        auditoriaService.registrar(
                responsable,
                activo ? "ACTIVAR" : "DESACTIVAR",
                "PRODUCTO",
                producto.getId(),
                valorAnterior,
                obtenerResumen(producto)
        );

        return ProductoMapper.convertirDto(producto);
    }

    @Transactional(readOnly = true)
    public List<ProductoRespuestaDto> buscar(
            String nombre,
            String codigo,
            String categoria,
            BigDecimal precioMinimo,
            BigDecimal precioMaximo,
            Boolean activo
    ) {
        if (precioMinimo != null && precioMinimo.signum() < 0
                || precioMaximo != null && precioMaximo.signum() < 0) {

            throw new ReglaNegocioException(
                    "Los precios de busqueda no pueden ser negativos"
            );
        }

        if (precioMinimo != null && precioMaximo != null
                && precioMinimo.compareTo(precioMaximo) > 0) {

            throw new ReglaNegocioException(
                    "El precio minimo no puede superar el maximo"
            );
        }

        Specification<Producto> especificacion =
                (root, query, cb) -> {

                    List<Predicate> filtros = new ArrayList<>();

                    if (nombre != null && !nombre.isBlank()) {
                        filtros.add(cb.like(
                                cb.lower(root.get("nombre")),
                                "%" + nombre.trim()
                                        .toLowerCase(Locale.ROOT) + "%"
                        ));
                    }

                    if (codigo != null && !codigo.isBlank()) {
                        filtros.add(cb.equal(
                                root.get("codigo"),
                                normalizarCodigo(codigo)
                        ));
                    }

                    if (categoria != null && !categoria.isBlank()) {
                        filtros.add(cb.equal(
                                cb.lower(root.get("categoria")),
                                categoria.trim().toLowerCase(Locale.ROOT)
                        ));
                    }

                    if (precioMinimo != null) {
                        filtros.add(cb.greaterThanOrEqualTo(
                                root.<BigDecimal>get("precio"),
                                precioMinimo
                        ));
                    }

                    if (precioMaximo != null) {
                        filtros.add(cb.lessThanOrEqualTo(
                                root.<BigDecimal>get("precio"),
                                precioMaximo
                        ));
                    }

                    if (activo != null) {
                        filtros.add(cb.equal(
                                root.get("activo"),
                                activo
                        ));
                    }

                    return cb.and(filtros.toArray(new Predicate[0]));
                };

        return productoRepository.findAll(especificacion)
                .stream()
                .map(ProductoMapper::convertirDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoRespuestaDto> consultarActivos() {

        return productoRepository.findByActivoTrue()
                .stream()
                .map(ProductoMapper::convertirDto)
                .toList();
    }

    private Producto buscarProducto(Long id) {

        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Producto no encontrado con ID: " + id
                ));
    }

    private String normalizarCodigo(String codigo) {

        return codigo.trim().toUpperCase(Locale.ROOT);
    }

    private String obtenerResumen(Producto producto) {

        return ProductoMapper.convertirDto(producto).toString();
    }
}