package com.ecommerce.service;

import com.ecommerce.dto.orden.OrdenSolicitudDto;
import com.ecommerce.dto.orden.OrdenRespuestaDto;
import com.ecommerce.dto.orden.DetalleOrdenSolicitudDto;
import com.ecommerce.entity.*;
import com.ecommerce.exception.RecursoNoEncontradoException;
import com.ecommerce.exception.ReglaNegocioException;
import com.ecommerce.mapper.OrdenMapper;
import com.ecommerce.repository.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final DetalleOrdenRepository detalleOrdenRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;

    private final InventarioService inventarioService;
    private final DescuentoService descuentoService;
    private final AuditoriaService auditoriaService;

    @Transactional
    public OrdenRespuestaDto crear(
            Long usuarioId,
            OrdenSolicitudDto dto,
            String responsable
    ) {
        Usuario usuario = buscarUsuario(usuarioId);

        if (!usuario.isActivo() || usuario.getRol() != Rol.CLIENTE) {
            throw new ReglaNegocioException(
                    "El usuario no esta habilitado para realizar compras"
            );
        }

        Orden orden = new Orden();

        orden.setUsuario(usuario);
        orden.setAleatoria(dto.aleatoria());

        Map<Long, Integer> productosSolicitados =
                obtenerProductosSolicitados(dto);

        List<DetalleOrden> detalles = new ArrayList<>();

        for (Map.Entry<Long, Integer> item
                : productosSolicitados.entrySet()) {

            Producto producto = buscarProducto(item.getKey());

            Integer cantidad = item.getValue();

            inventarioService.descontarExistencias(
                    producto.getId(),
                    cantidad,
                    responsable
            );

            DetalleOrden detalle = new DetalleOrden();

            detalle.setOrden(orden);
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());

            detalles.add(detalle);
        }

        BigDecimal subtotal = detalles.stream()
                .map(DetalleOrden::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal porcentaje =
                descuentoService.calcularPorcentajeDescuento(
                        usuarioId,
                        dto.aleatoria()
                );

        BigDecimal valorDescuento =
                descuentoService.calcularValorDescuento(
                        subtotal,
                        porcentaje
                );

        BigDecimal total = subtotal.subtract(valorDescuento);

        orden.setSubtotal(subtotal);
        orden.setPorcentajeDescuento(porcentaje);
        orden.setValorDescuento(valorDescuento);
        orden.setTotal(total);
        orden.setEstado(EstadoOrden.PENDIENTE);

        ordenRepository.save(orden);

        detalleOrdenRepository.saveAll(detalles);

        OrdenRespuestaDto respuesta =
                OrdenMapper.convertirDto(orden, detalles);

        auditoriaService.registrar(
                responsable,
                "CREAR",
                "ORDEN",
                orden.getId(),
                null,
                respuesta.toString()
        );

        return respuesta;
    }

    @Transactional(readOnly = true)
    public List<OrdenRespuestaDto> consultarTodos() {

        return ordenRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrdenRespuestaDto consultarPorId(Long id) {

        return convertirRespuesta(buscarOrden(id));
    }

    @Transactional(readOnly = true)
    public List<OrdenRespuestaDto> consultarPorUsuario(
            Long usuarioId
    ) {
        return ordenRepository
                .findByUsuario_IdOrderByFechaCreacionDesc(usuarioId)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional
    public OrdenRespuestaDto completar(
            Long id,
            String responsable
    ) {
        Orden orden = buscarOrden(id);

        validarOrdenPendiente(orden);

        orden.setEstado(EstadoOrden.COMPLETADA);

        ordenRepository.saveAndFlush(orden);

        auditoriaService.registrar(
                responsable,
                "COMPLETAR",
                "ORDEN",
                id,
                EstadoOrden.PENDIENTE.name(),
                EstadoOrden.COMPLETADA.name()
        );

        return convertirRespuesta(orden);
    }

    @Transactional
    public OrdenRespuestaDto cancelar(
            Long id,
            String responsable
    ) {
        Orden orden = buscarOrden(id);

        validarOrdenPendiente(orden);

        orden.setEstado(EstadoOrden.CANCELADA);

        ordenRepository.saveAndFlush(orden);

        List<DetalleOrden> detalles =
                detalleOrdenRepository.findByOrden_Id(id);

        for (DetalleOrden detalle : detalles) {

            inventarioService.restaurarExistencias(
                    detalle.getProducto().getId(),
                    detalle.getCantidad(),
                    responsable
            );
        }

        auditoriaService.registrar(
                responsable,
                "CANCELAR",
                "ORDEN",
                id,
                EstadoOrden.PENDIENTE.name(),
                EstadoOrden.CANCELADA.name()
        );

        return OrdenMapper.convertirDto(orden, detalles);
    }

    private Map<Long, Integer> obtenerProductosSolicitados(
            OrdenSolicitudDto dto
    ) {
        Map<Long, Integer> productos = new TreeMap<>();

        if (dto.aleatoria()) {

            if (dto.detalles() != null
                    && !dto.detalles().isEmpty()) {

                throw new ReglaNegocioException(
                        "Una orden aleatoria no permite seleccionar productos"
                );
            }

            Producto producto = seleccionarProductoAleatorio();

            productos.put(producto.getId(), 1);

            return productos;
        }

        if (dto.detalles() == null
                || dto.detalles().isEmpty()) {

            throw new ReglaNegocioException(
                    "La orden debe contener al menos un producto"
            );
        }

        for (DetalleOrdenSolicitudDto detalle : dto.detalles()) {

            if (detalle == null
                    || detalle.productoId() == null
                    || detalle.cantidad() == null
                    || detalle.cantidad() <= 0) {

                throw new ReglaNegocioException(
                        "Los productos y cantidades deben ser validos"
                );
            }

            productos.merge(
                    detalle.productoId(),
                    detalle.cantidad(),
                    (anterior, nueva) -> {

                        if (nueva > Integer.MAX_VALUE - anterior) {
                            throw new ReglaNegocioException(
                                    "Cantidad maxima de producto superada"
                            );
                        }

                        return anterior + nueva;
                    }
            );
        }

        return productos;
    }

    private Producto seleccionarProductoAleatorio() {

        List<Producto> disponibles = inventarioRepository
                .findAll()
                .stream()
                .filter(inventario ->
                        inventario.getCantidad() > 0
                                && inventario.getProducto().isActivo()
                )
                .map(Inventario::getProducto)
                .toList();

        if (disponibles.isEmpty()) {
            throw new ReglaNegocioException(
                    "No existen productos disponibles para una orden aleatoria"
            );
        }

        int indice = ThreadLocalRandom.current()
                .nextInt(disponibles.size());

        return disponibles.get(indice);
    }

    private void validarOrdenPendiente(Orden orden) {

        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new ReglaNegocioException(
                    "La orden debe estar en estado PENDIENTE"
            );
        }
    }

    private OrdenRespuestaDto convertirRespuesta(Orden orden) {

        List<DetalleOrden> detalles =
                detalleOrdenRepository.findByOrden_Id(
                        orden.getId()
                );

        return OrdenMapper.convertirDto(orden, detalles);
    }

    private Orden buscarOrden(Long id) {

        return ordenRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Orden no encontrada con ID: " + id
                ));
    }

    private Usuario buscarUsuario(Long id) {

        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Usuario no encontrado con ID: " + id
                ));
    }

    private Producto buscarProducto(Long id) {

        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Producto no encontrado con ID: " + id
                ));
    }
}