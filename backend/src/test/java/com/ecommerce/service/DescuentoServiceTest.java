package com.ecommerce.service;

import com.ecommerce.entity.EstadoOrden;
import com.ecommerce.entity.Promocion;
import com.ecommerce.repository.OrdenRepository;
import com.ecommerce.repository.PromocionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DescuentoServiceTest {

    @Mock
    private PromocionRepository promocionRepository;

    @Mock
    private OrdenRepository ordenRepository;

    @InjectMocks
    private DescuentoService descuentoService;

    private Promocion promocion;

    @BeforeEach
    void preparar() {

        promocion = new Promocion();

        promocion.setHoraInicio(LocalTime.of(8, 0));
        promocion.setHoraFin(LocalTime.of(18, 0));
        promocion.setDescuentoNormal(new BigDecimal("10"));
        promocion.setDescuentoAleatorio(new BigDecimal("50"));
        promocion.setDescuentoFrecuente(new BigDecimal("5"));
        promocion.setMinimoComprasFrecuente(5);
        promocion.setActivo(true);
    }

    @Test
    void debeAplicarDescuentoNormal() {

        comprobarDescuento(12, false, 0, "10");
    }

    @Test
    void debeAplicarDescuentoAleatorio() {

        comprobarDescuento(12, true, 0, "50");
    }

    @Test
    void debeAplicarDescuentoFrecuente() {

        comprobarDescuento(12, false, 5, "15");
    }

    @Test
    void debeAplicarDescuentoAleatorioFrecuente() {

        comprobarDescuento(12, true, 5, "55");
    }

    @Test
    void noDebeAplicarDescuentoFueraDelHorario() {

        comprobarDescuento(20, false, 0, "0");
    }

    @Test
    void debeAplicarFidelidadFueraDelHorario() {

        comprobarDescuento(20, false, 5, "5");
    }

    @Test
    void noDebeAplicarDescuentoSinPromocionActiva() {

        when(promocionRepository.findByActivoTrue())
                .thenReturn(Optional.empty());

        BigDecimal resultado =
                descuentoService.calcularPorcentajeDescuento(
                        1L, false
                );

        assertEquals(
                0,
                BigDecimal.ZERO.compareTo(resultado)
        );
    }

    @Test
    void debeCalcularValorDescuento() {

        BigDecimal resultado =
                descuentoService.calcularValorDescuento(
                        new BigDecimal("100000"),
                        new BigDecimal("15")
                );

        assertEquals(
                new BigDecimal("15000.00"),
                resultado
        );
    }

    private void comprobarDescuento(
            int hora,
            boolean aleatoria,
            long compras,
            String esperado
    ) {
        when(promocionRepository.findByActivoTrue())
                .thenReturn(Optional.of(promocion));

        when(ordenRepository.countByUsuario_IdAndEstado(
                1L, EstadoOrden.COMPLETADA
        )).thenReturn(compras);

        LocalTime horaPrueba = LocalTime.of(hora, 0);

        ZoneId zona = ZoneId.of("America/Bogota");

        try (MockedStatic<LocalTime> reloj =
                     mockStatic(LocalTime.class, CALLS_REAL_METHODS)) {

            reloj.when(() -> LocalTime.now(zona))
                    .thenReturn(horaPrueba);

            BigDecimal resultado =
                    descuentoService.calcularPorcentajeDescuento(
                            1L, aleatoria
                    );

            assertEquals(
                    0,
                    new BigDecimal(esperado).compareTo(resultado)
            );
        }
    }
}