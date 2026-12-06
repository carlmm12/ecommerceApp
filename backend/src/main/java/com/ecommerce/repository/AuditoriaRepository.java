package com.ecommerce.repository;

import com.ecommerce.entity.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    List<Auditoria> findAllByOrderByFechaCreacionDesc();

    List<Auditoria> findByEntidadAndEntidadIdOrderByFechaCreacionDesc(
            String entidad,
            Long entidadId
    );
}