package com.ecommerce.service;

import com.ecommerce.dto.inventario.InventarioSolicitudDto;
import com.ecommerce.entity.Inventario;
import com.ecommerce.entity.Producto;
import com.ecommerce.exception.ReglaNegocioException;
import com.ecommerce.repository.InventarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @Mock
    private AuditoriaService auditoriaService;

    @InjectMocks
    private InventarioService inventarioService;

    private Inventario inventario;

    @BeforeEach
    void preparar() {

        Producto producto = new Producto();

        producto.setId(1L);
        producto.setNombre("Monitor");
        producto.setActivo(true);

        inventario = new Inventario();

        inventario.setId(1L);
        inventario.setProducto(producto);
        inventario.setCantidad(100);
    }

    @Test
    void debeDescontarExistencias() {

        when(inventarioRepository.findByProducto_Id(1L))
                .thenReturn(Optional.of(inventario));

        inventarioService.descontarExistencias(
                1L, 20, "cliente"
        );

        assertEquals(80, inventario.getCantidad());

        verify(inventarioRepository)
                .saveAndFlush(inventario);
    }

    @Test
    void debeRestaurarExistencias() {

        when(inventarioRepository.findByProducto_Id(1L))
                .thenReturn(Optional.of(inventario));

        inventarioService.restaurarExistencias(
                1L, 20, "cliente"
        );

        assertEquals(120, inventario.getCantidad());

        verify(inventarioRepository)
                .saveAndFlush(inventario);
    }

    @Test
    void debeRechazarInventarioInsuficiente() {

        when(inventarioRepository.findByProducto_Id(1L))
                .thenReturn(Optional.of(inventario));

        assertThrows(
                ReglaNegocioException.class,
                () -> inventarioService.descontarExistencias(
                        1L, 200, "cliente"
                )
        );

        assertEquals(100, inventario.getCantidad());

        verify(inventarioRepository, never())
                .saveAndFlush(any(Inventario.class));
    }

    @Test
    void debeRechazarCantidadNegativa() {

        when(inventarioRepository.findByProducto_Id(1L))
                .thenReturn(Optional.of(inventario));

        InventarioSolicitudDto dto =
                new InventarioSolicitudDto(-10);

        assertThrows(
                ReglaNegocioException.class,
                () -> inventarioService.actualizar(
                        1L, dto, "admin"
                )
        );

        assertEquals(100, inventario.getCantidad());
    }

    @Test
    void debeActualizarInventario() {

        when(inventarioRepository.findByProducto_Id(1L))
                .thenReturn(Optional.of(inventario));

        InventarioSolicitudDto dto =
                new InventarioSolicitudDto(50);

        inventarioService.actualizar(
                1L, dto, "admin"
        );

        assertEquals(50, inventario.getCantidad());

        verify(inventarioRepository)
                .saveAndFlush(inventario);
    }

    @Test
    void debeRechazarProductoInactivo() {

        inventario.getProducto().setActivo(false);

        when(inventarioRepository.findByProducto_Id(1L))
                .thenReturn(Optional.of(inventario));

        assertThrows(
                ReglaNegocioException.class,
                () -> inventarioService.descontarExistencias(
                        1L, 10, "cliente"
                )
        );

        assertEquals(100, inventario.getCantidad());
    }
}