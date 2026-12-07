package com.ecommerce.service;

import com.ecommerce.repository.ReporteRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteService {

    private final ReporteRepository reporteRepository;

    public List<Map<String, Object>> consultarProductosActivos() {

        return reporteRepository.consultarProductosActivos();
    }

    public List<Map<String, Object>> consultarProductosMasVendidos() {

        return reporteRepository.consultarProductosMasVendidos();
    }

    public List<Map<String, Object>> consultarClientesFrecuentes() {

        return reporteRepository.consultarClientesFrecuentes();
    }
}