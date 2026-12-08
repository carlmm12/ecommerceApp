package com.ecommerce.service;

import com.ecommerce.dto.promocion.PromocionSolicitudDto;
import com.ecommerce.dto.promocion.PromocionRespuestaDto;
import com.ecommerce.entity.Promocion;
import com.ecommerce.exception.ConflictoException;
import com.ecommerce.exception.RecursoNoEncontradoException;
import com.ecommerce.exception.ReglaNegocioException;
import com.ecommerce.mapper.PromocionMapper;
import com.ecommerce.repository.PromocionRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class PromocionService {

    private final PromocionRepository promocionRepository;
    private final AuditoriaService auditoriaService;

    @Transactional
    public PromocionRespuestaDto crear(
            PromocionSolicitudDto dto,
            String responsable
    ) {
        validarConfiguracion(dto);

        if (dto.activo()) {
            validarPromocionActiva(null);
        }

        Promocion promocion =
                PromocionMapper.convertirEntidad(dto);

        promocionRepository.saveAndFlush(promocion);

        auditoriaService.registrar(
                responsable,
                "CREAR",
                "PROMOCION",
                promocion.getId(),
                null,
                obtenerResumen(promocion)
        );

        return PromocionMapper.convertirDto(promocion);
    }

    @Transactional(readOnly = true)
    public List<PromocionRespuestaDto> consultarTodos() {

        return promocionRepository.findAll()
                .stream()
                .map(PromocionMapper::convertirDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PromocionRespuestaDto consultarPorId(Long id) {

        return PromocionMapper.convertirDto(
                buscarPromocion(id)
        );
    }

    @Transactional
    public PromocionRespuestaDto actualizar(
            Long id,
            PromocionSolicitudDto dto,
            String responsable
    ) {
        Promocion promocion = buscarPromocion(id);

        validarConfiguracion(dto);

        if (dto.activo()) {
            validarPromocionActiva(id);
        }

        String valorAnterior = obtenerResumen(promocion);

        PromocionMapper.actualizarEntidad(promocion, dto);

        promocionRepository.saveAndFlush(promocion);

        auditoriaService.registrar(
                responsable,
                "ACTUALIZAR",
                "PROMOCION",
                promocion.getId(),
                valorAnterior,
                obtenerResumen(promocion)
        );

        return PromocionMapper.convertirDto(promocion);
    }

    private Promocion buscarPromocion(Long id) {

        return promocionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Promocion no encontrada con ID: " + id
                ));
    }

    private void validarConfiguracion(
            PromocionSolicitudDto dto
    ) {
        if (dto.horaInicio().equals(dto.horaFin())) {
            throw new ReglaNegocioException(
                    "La hora de inicio y fin deben ser diferentes"
            );
        }

        BigDecimal limite = new BigDecimal("100");

        BigDecimal descuentoNormalTotal =
                dto.descuentoNormal()
                        .add(dto.descuentoFrecuente());

        BigDecimal descuentoAleatorioTotal =
                dto.descuentoAleatorio()
                        .add(dto.descuentoFrecuente());

        if (descuentoNormalTotal.compareTo(limite) > 0
                || descuentoAleatorioTotal.compareTo(limite) > 0) {

            throw new ReglaNegocioException(
                    "El descuento acumulado no puede superar el 100%"
            );
        }
    }

    private void validarPromocionActiva(Long id) {

        promocionRepository.findByActivoTrue()
                .ifPresent(promocion -> {

                    if (!Objects.equals(promocion.getId(), id)) {
                        throw new ConflictoException(
                                "Ya existe una promocion activa"
                        );
                    }
                });
    }

    private String obtenerResumen(Promocion promocion) {

        return PromocionMapper.convertirDto(promocion)
                .toString();
    }
}