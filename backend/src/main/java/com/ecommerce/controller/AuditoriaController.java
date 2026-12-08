package com.ecommerce.controller;

import com.ecommerce.dto.auditoria.AuditoriaRespuestaDto;
import com.ecommerce.service.AuditoriaService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auditorias")
@RequiredArgsConstructor
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    @GetMapping
    public ResponseEntity<List<AuditoriaRespuestaDto>> consultarTodos() {

        return ResponseEntity.ok(
                auditoriaService.consultarTodas()
        );
    }

    @GetMapping("/{entidad}/{entidadId}")
    public ResponseEntity<List<AuditoriaRespuestaDto>> consultarPorEntidad(
            @PathVariable String entidad,
            @PathVariable Long entidadId
    ) {
        return ResponseEntity.ok(
                auditoriaService.consultarPorEntidad(
                        entidad,
                        entidadId
                )
        );
    }
}