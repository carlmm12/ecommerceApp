package com.ecommerce.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class ReporteRepository {

    private final JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> consultarProductosActivos() {
        return jdbcTemplate.queryForList("""
                SELECT *
                FROM vw_productos_activos
                ORDER BY nombre ASC, id ASC
                """);
    }

    public List<Map<String, Object>> consultarProductosMasVendidos() {
        return jdbcTemplate.queryForList("""
                SELECT *
                FROM vw_productos_mas_vendidos
                ORDER BY unidades_vendidas DESC, id ASC
                """);
    }

    public List<Map<String, Object>> consultarClientesFrecuentes() {
        return jdbcTemplate.queryForList("""
                SELECT *
                FROM vw_clientes_frecuentes
                ORDER BY total_compras DESC, id ASC
                """);
    }
}