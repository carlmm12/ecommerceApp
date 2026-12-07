package com.ecommerce.service;

import com.ecommerce.entity.EstadoOrden;
import com.ecommerce.entity.Promocion;
import com.ecommerce.repository.OrdenRepository;
import com.ecommerce.repository.PromocionRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DescuentoService {

    private static final ZoneId ZONA_HORARIA =
            ZoneId.of("America/Bogota");

    private final PromocionRepository promocionRepository;
    private final OrdenRepository ordenRepository;

    @Transactional(readOnly = true)
    public BigDecimal calcularPorcentajeDescuento(
            Long usuarioId,
            boolean aleatoria
    ) {
        Optional<Promocion> promocionActiva =
                promocionRepository.findByActivoTrue();

        if (promocionActiva.isEmpty()) {
            return BigDecimal.ZERO;
        }

        Promocion promocion = promocionActiva.get();

        BigDecimal descuento = BigDecimal.ZERO;

        LocalTime horaActual = LocalTime.now(ZONA_HORARIA);

        if (estaDentroDelHorario(
                horaActual,
                promocion.getHoraInicio(),
                promocion.getHoraFin()
        )) {
            descuento = aleatoria
                    ? promocion.getDescuentoAleatorio()
                    : promocion.getDescuentoNormal();
        }

        if (esClienteFrecuente(usuarioId, promocion)) {

            descuento = descuento.add(
                    promocion.getDescuentoFrecuente()
            );
        }

        return descuento;
    }

    public BigDecimal calcularValorDescuento(
            BigDecimal subtotal,
            BigDecimal porcentaje
    ) {
        return subtotal.multiply(porcentaje)
                .divide(
                        new BigDecimal("100"),
                        2,
                        RoundingMode.HALF_UP
                );
    }

    private boolean esClienteFrecuente(
            Long usuarioId,
            Promocion promocion
    ) {
        long comprasCompletadas = ordenRepository
                .countByUsuario_IdAndEstado(
                        usuarioId,
                        EstadoOrden.COMPLETADA
                );

        return comprasCompletadas
                >= promocion.getMinimoComprasFrecuente();
    }

    private boolean estaDentroDelHorario(
            LocalTime horaActual,
            LocalTime horaInicio,
            LocalTime horaFin
    ) {
        if (horaInicio.equals(horaFin)) {
            return false;
        }

        if (horaInicio.isBefore(horaFin)) {

            return !horaActual.isBefore(horaInicio)
                    && horaActual.isBefore(horaFin);
        }

        return !horaActual.isBefore(horaInicio)
                || horaActual.isBefore(horaFin);
    }
}