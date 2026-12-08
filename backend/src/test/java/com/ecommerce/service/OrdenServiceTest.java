package com.ecommerce.service;

import com.ecommerce.dto.orden.OrdenSolicitudDto;
import com.ecommerce.dto.orden.OrdenRespuestaDto;
import com.ecommerce.dto.orden.DetalleOrdenSolicitudDto;
import com.ecommerce.entity.*;
import com.ecommerce.exception.ReglaNegocioException;
import com.ecommerce.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrdenServiceTest {

    @Mock
    private OrdenRepository ordenRepository;

    @Mock
    private DetalleOrdenRepository detalleOrdenRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private InventarioRepository inventarioRepository;

    @Mock
    private InventarioService inventarioService;

    @Mock
    private DescuentoService descuentoService;

    @Mock
    private AuditoriaService auditoriaService;

    @InjectMocks
    private OrdenService ordenService;

    private Usuario usuario;
    private Producto producto;
    private Orden orden;
    private DetalleOrden detalle;

    @BeforeEach
    void preparar() {

        usuario = new Usuario();

        usuario.setId(1L);
        usuario.setRol(Rol.CLIENTE);
        usuario.setActivo(true);

        producto = new Producto();

        producto.setId(1L);
        producto.setNombre("Monitor");
        producto.setPrecio(new BigDecimal("100000"));
        producto.setActivo(true);

        orden = new Orden();

        orden.setId(1L);
        orden.setUsuario(usuario);
        orden.setEstado(EstadoOrden.PENDIENTE);
        orden.setSubtotal(new BigDecimal("200000"));
        orden.setPorcentajeDescuento(new BigDecimal("10"));
        orden.setValorDescuento(new BigDecimal("20000"));
        orden.setTotal(new BigDecimal("180000"));

        detalle = new DetalleOrden();

        detalle.setId(1L);
        detalle.setOrden(orden);
        detalle.setProducto(producto);
        detalle.setCantidad(2);
        detalle.setPrecioUnitario(producto.getPrecio());
    }

    @Test
    void debeCompletarOrdenPendiente() {

        when(ordenRepository.findById(1L))
                .thenReturn(Optional.of(orden));

        when(detalleOrdenRepository.findByOrden_Id(1L))
                .thenReturn(List.of(detalle));

        OrdenRespuestaDto respuesta =
                ordenService.completar(1L, "admin");

        assertEquals(
                EstadoOrden.COMPLETADA,
                respuesta.estado()
        );

        verify(ordenRepository).saveAndFlush(orden);

        verifyNoInteractions(inventarioService);
    }

    @Test
    void debeCancelarOrdenYRestaurarInventario() {

        when(ordenRepository.findById(1L))
                .thenReturn(Optional.of(orden));

        when(detalleOrdenRepository.findByOrden_Id(1L))
                .thenReturn(List.of(detalle));

        OrdenRespuestaDto respuesta =
                ordenService.cancelar(1L, "cliente");

        assertEquals(
                EstadoOrden.CANCELADA,
                respuesta.estado()
        );

        verify(inventarioService)
                .restaurarExistencias(1L, 2, "cliente");
    }

    @Test
    void noDebeCancelarOrdenCompletada() {

        orden.setEstado(EstadoOrden.COMPLETADA);

        when(ordenRepository.findById(1L))
                .thenReturn(Optional.of(orden));

        assertThrows(
                ReglaNegocioException.class,
                () -> ordenService.cancelar(1L, "cliente")
        );

        verifyNoInteractions(inventarioService);
    }

    @Test
    void noDebeCancelarDosVeces() {

        orden.setEstado(EstadoOrden.CANCELADA);

        when(ordenRepository.findById(1L))
                .thenReturn(Optional.of(orden));

        assertThrows(
                ReglaNegocioException.class,
                () -> ordenService.cancelar(1L, "cliente")
        );

        verifyNoInteractions(inventarioService);
    }

    @Test
    void noDebeCrearOrdenSinProductos() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        OrdenSolicitudDto dto =
                new OrdenSolicitudDto(false, List.of());

        assertThrows(
                ReglaNegocioException.class,
                () -> ordenService.crear(1L, dto, "cliente")
        );

        verifyNoInteractions(inventarioService);
    }

    @Test
    void noDebeCrearOrdenConUsuarioInactivo() {

        usuario.setActivo(false);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        OrdenSolicitudDto dto = new OrdenSolicitudDto(
                false,
                List.of(new DetalleOrdenSolicitudDto(1L, 2))
        );

        assertThrows(
                ReglaNegocioException.class,
                () -> ordenService.crear(1L, dto, "cliente")
        );

        verifyNoInteractions(inventarioService);
    }

    @Test
    void debeCrearOrdenConDescuento() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(productoRepository.findById(1L))
                .thenReturn(Optional.of(producto));

        when(descuentoService.calcularPorcentajeDescuento(
                1L, false
        )).thenReturn(new BigDecimal("10"));

        when(descuentoService.calcularValorDescuento(
                new BigDecimal("200000"),
                new BigDecimal("10")
        )).thenReturn(new BigDecimal("20000"));

        when(ordenRepository.save(any(Orden.class)))
                .thenAnswer(invocacion -> {

                    Orden nueva = invocacion.getArgument(0);
                    nueva.setId(2L);

                    return nueva;
                });

        OrdenSolicitudDto dto = new OrdenSolicitudDto(
                false,
                List.of(new DetalleOrdenSolicitudDto(1L, 2))
        );

        OrdenRespuestaDto respuesta =
                ordenService.crear(1L, dto, "cliente");

        assertEquals(
                new BigDecimal("180000"),
                respuesta.total()
        );

        assertEquals(
                EstadoOrden.PENDIENTE,
                respuesta.estado()
        );

        verify(inventarioService)
                .descontarExistencias(1L, 2, "cliente");

        verify(detalleOrdenRepository).saveAll(anyList());
    }
}