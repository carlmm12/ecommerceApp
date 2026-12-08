package com.ecommerce.repository;

import com.ecommerce.entity.Promocion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PromocionRepository extends JpaRepository<Promocion, Long> {

    Optional<Promocion> findByActivoTrue();
}