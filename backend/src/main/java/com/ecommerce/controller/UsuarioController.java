package com.ecommerce.controller;

import com.ecommerce.dto.usuario.UsuarioActualizacionDto;
import com.ecommerce.dto.usuario.UsuarioRespuestaDto;
import com.ecommerce.service.UsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<List<UsuarioRespuestaDto>> consultarTodos() {

        return ResponseEntity.ok(
                usuarioService.consultarTodos()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioRespuestaDto> consultarPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                usuarioService.consultarPorId(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioRespuestaDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioActualizacionDto dto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                usuarioService.actualizar(
                        id,
                        dto,
                        jwt.getClaimAsString("correo")
                )
        );
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<UsuarioRespuestaDto> cambiarEstado(
            @PathVariable Long id,
            @RequestParam boolean activo,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                usuarioService.cambiarEstado(
                        id,
                        activo,
                        jwt.getClaimAsString("correo")
                )
        );
    }
}