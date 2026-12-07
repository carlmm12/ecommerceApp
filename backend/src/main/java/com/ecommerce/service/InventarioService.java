package com.ecommerce.service;

import com.ecommerce.dto.inventario.InventarioSolicitudDto;
import com.ecommerce.dto.inventario.InventarioRespuestaDto;
import com.ecommerce.entity.Inventario;
import com.ecommerce.exception.RecursoNoEncontradoException;
import com.ecommerce.exception.ReglaNegocioException;
import com.ecommerce.mapper.InventarioMapper;
import com.ecommerce.repository.InventarioRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventarioService {

    private final InventarioRepository inventarioRepository;
    private final AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public List<InventarioRespuestaDto> consultarTodos() {

        return inventarioRepository.findAll()
                .stream()
                .map(InventarioMapper::convertirDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public InventarioRespuestaDto consultarPorProducto(Long productoId) {

        return InventarioMapper.convertirDto(
                buscarInventario(productoId)
        );
    }

    @Transactional
    public InventarioRespuestaDto actualizar(
            Long productoId,
            InventarioSolicitudDto dto,
            String responsable
    ) {
        Inventario inventario = buscarInventario(productoId);

        if (dto.cantidad() == null || dto.cantidad() < 0) {
            throw new ReglaNegocioException(
                    "La cantidad no puede ser nula ni negativa"
            );
        }

        actualizarCantidad(
                inventario,
                dto.cantidad(),
                "ACTUALIZAR",
                responsable
        );

        return InventarioMapper.convertirDto(inventario);
    }

    @Transactional
    public void descontarExistencias(
            Long productoId,
            Integer cantidad,
            String responsable
    ) {
        validarCantidad(cantidad);

        Inventario inventario = buscarInventario(productoId);

        if (!inventario.getProducto().isActivo()) {
            throw new ReglaNegocioException(
                    "El producto no esta activo"
            );
        }

        if (inventario.getCantidad() < cantidad) {
            throw new ReglaNegocioException(
                    "Inventario insuficiente para el producto: "
                            + inventario.getProducto().getNombre()
            );
        }

        actualizarCantidad(
                inventario,
                inventario.getCantidad() - cantidad,
                "SALIDA",
                responsable
        );
    }

    @Transactional
    public void restaurarExistencias(
            Long productoId,
            Integer cantidad,
            String responsable
    ) {
        validarCantidad(cantidad);

        Inventario inventario = buscarInventario(productoId);

        if (cantidad > Integer.MAX_VALUE - inventario.getCantidad()) {
            throw new ReglaNegocioException(
                    "Se supera la capacidad maxima del inventario"
            );
        }

        actualizarCantidad(
                inventario,
                inventario.getCantidad() + cantidad,
                "RESTAURAR",
                responsable
        );
    }

    private Inventario buscarInventario(Long productoId) {

        return inventarioRepository.findByProducto_Id(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Inventario no encontrado para el producto: "
                                + productoId
                ));
    }

    private void validarCantidad(Integer cantidad) {

        if (cantidad == null || cantidad <= 0) {
            throw new ReglaNegocioException(
                    "La cantidad debe ser mayor a cero"
            );
        }
    }

    private void actualizarCantidad(
            Inventario inventario,
            Integer nuevaCantidad,
            String accion,
            String responsable
    ) {
        Integer cantidadAnterior = inventario.getCantidad();

        inventario.setCantidad(nuevaCantidad);

        inventarioRepository.saveAndFlush(inventario);

        auditoriaService.registrar(
                responsable,
                accion,
                "INVENTARIO",
                inventario.getId(),
                "{\"cantidad\":" + cantidadAnterior + "}",
                "{\"cantidad\":" + nuevaCantidad + "}"
        );
    }
}