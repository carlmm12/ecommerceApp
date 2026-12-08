package com.ecommerce.repository;

import com.ecommerce.entity.Orden;
import com.ecommerce.entity.EstadoOrden;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrdenRepository extends JpaRepository<Orden, Long> {

    List<Orden> findByUsuario_IdOrderByFechaCreacionDesc(Long usuarioId);

    List<Orden> findByEstado(EstadoOrden estado);

    long countByUsuario_IdAndEstado(
            Long usuarioId,
            EstadoOrden estado
    );
}