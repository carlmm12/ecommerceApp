package com.ecommerce.controller;

import com.ecommerce.dto.promocion.PromocionSolicitudDto;
import com.ecommerce.dto.promocion.PromocionRespuestaDto;
import com.ecommerce.service.PromocionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/promociones")
@RequiredArgsConstructor
public class PromocionController {

    private final PromocionService promocionService;

    @PostMapping
    public ResponseEntity<PromocionRespuestaDto> crear(
            @Valid @RequestBody PromocionSolicitudDto dto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(promocionService.crear(
                        dto,
                        jwt.getClaimAsString("correo")
                ));
    }

    @GetMapping
    public ResponseEntity<List<PromocionRespuestaDto>> consultarTodos() {

        return ResponseEntity.ok(
                promocionService.consultarTodos()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<PromocionRespuestaDto> consultarPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                promocionService.consultarPorId(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<PromocionRespuestaDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PromocionSolicitudDto dto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                promocionService.actualizar(
                        id,
                        dto,
                        jwt.getClaimAsString("correo")
                )
        );
    }
}