package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.Instant;

@Entity
@Table(name = "promociones")
@Getter
@Setter
@NoArgsConstructor
public class Promocion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false)
    private LocalTime horaInicio;

    @Column(nullable = false)
    private LocalTime horaFin;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal descuentoNormal =
            new BigDecimal("10.00");

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal descuentoAleatorio =
            new BigDecimal("50.00");

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal descuentoFrecuente =
            new BigDecimal("5.00");

    @Column(nullable = false)
    private Integer minimoComprasFrecuente = 5;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(nullable = false)
    private Instant fechaActualizacion;

    @PrePersist
    @PreUpdate
    private void registrarFechaActualizacion() {
        fechaActualizacion = Instant.now();
    }
}