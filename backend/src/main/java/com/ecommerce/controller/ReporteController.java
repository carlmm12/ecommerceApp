package com.ecommerce.controller;

import com.ecommerce.service.ReporteService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping("/productos-activos")
    public ResponseEntity<List<Map<String, Object>>>
    consultarProductosActivos() {

        return ResponseEntity.ok(
                reporteService.consultarProductosActivos()
        );
    }

    @GetMapping("/productos-mas-vendidos")
    public ResponseEntity<List<Map<String, Object>>>
    consultarProductosMasVendidos() {

        return ResponseEntity.ok(
                reporteService.consultarProductosMasVendidos()
        );
    }

    @GetMapping("/clientes-frecuentes")
    public ResponseEntity<List<Map<String, Object>>>
    consultarClientesFrecuentes() {

        return ResponseEntity.ok(
                reporteService.consultarClientesFrecuentes()
        );
    }
}