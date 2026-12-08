package com.ecommerce.controller;

import com.ecommerce.dto.inventario.InventarioSolicitudDto;
import com.ecommerce.dto.inventario.InventarioRespuestaDto;
import com.ecommerce.service.InventarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventarios")
@RequiredArgsConstructor
public class InventarioController {

    private final InventarioService inventarioService;

    @GetMapping
    public ResponseEntity<List<InventarioRespuestaDto>> consultarTodos() {

        return ResponseEntity.ok(
                inventarioService.consultarTodos()
        );
    }

    @GetMapping("/{productoId}")
    public ResponseEntity<InventarioRespuestaDto> consultarPorProducto(
            @PathVariable Long productoId
    ) {
        return ResponseEntity.ok(
                inventarioService.consultarPorProducto(productoId)
        );
    }

    @PutMapping("/{productoId}")
    public ResponseEntity<InventarioRespuestaDto> actualizar(
            @PathVariable Long productoId,
            @Valid @RequestBody InventarioSolicitudDto dto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                inventarioService.actualizar(
                        productoId,
                        dto,
                        jwt.getClaimAsString("correo")
                )
        );
    }
}