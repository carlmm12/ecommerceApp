package com.ecommerce.controller;

import com.ecommerce.dto.orden.OrdenSolicitudDto;
import com.ecommerce.dto.orden.OrdenRespuestaDto;
import com.ecommerce.exception.RecursoNoEncontradoException;
import com.ecommerce.service.OrdenService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
@RequiredArgsConstructor
public class OrdenController {

    private final OrdenService ordenService;

    @PostMapping
    public ResponseEntity<OrdenRespuestaDto> crear(
            @Valid @RequestBody OrdenSolicitudDto dto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ordenService.crear(
                        obtenerUsuarioId(jwt),
                        dto,
                        jwt.getClaimAsString("correo")
                ));
    }

    @GetMapping
    public ResponseEntity<List<OrdenRespuestaDto>> consultarTodos(
            @AuthenticationPrincipal Jwt jwt
    ) {
        if (esAdministrador(jwt)) {
            return ResponseEntity.ok(
                    ordenService.consultarTodos()
            );
        }

        return ResponseEntity.ok(
                ordenService.consultarPorUsuario(
                        obtenerUsuarioId(jwt)
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrdenRespuestaDto> consultarPorId(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        OrdenRespuestaDto orden =
                ordenService.consultarPorId(id);

        validarAcceso(orden, jwt);

        return ResponseEntity.ok(orden);
    }

    @PatchMapping("/{id}/completar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<OrdenRespuestaDto> completar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                ordenService.completar(
                        id,
                        jwt.getClaimAsString("correo")
                )
        );
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<OrdenRespuestaDto> cancelar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        OrdenRespuestaDto orden =
                ordenService.consultarPorId(id);

        validarAcceso(orden, jwt);

        return ResponseEntity.ok(
                ordenService.cancelar(
                        id,
                        jwt.getClaimAsString("correo")
                )
        );
    }

    private void validarAcceso(
            OrdenRespuestaDto orden,
            Jwt jwt
    ) {
        if (!esAdministrador(jwt)
                && !orden.usuarioId().equals(obtenerUsuarioId(jwt))) {

            throw new RecursoNoEncontradoException(
                    "Orden no encontrada"
            );
        }
    }

    private Long obtenerUsuarioId(Jwt jwt) {

        return Long.valueOf(jwt.getSubject());
    }

    private boolean esAdministrador(Jwt jwt) {

        return "ADMINISTRADOR".equals(
                jwt.getClaimAsString("rol")
        );
    }
}