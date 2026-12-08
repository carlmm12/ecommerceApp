package com.ecommerce.controller;

import com.ecommerce.dto.producto.ProductoSolicitudDto;
import com.ecommerce.dto.producto.ProductoRespuestaDto;
import com.ecommerce.exception.RecursoNoEncontradoException;
import com.ecommerce.service.ProductoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @PostMapping
    public ResponseEntity<ProductoRespuestaDto> crear(
            @Valid @RequestBody ProductoSolicitudDto dto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(productoService.crear(
                        dto,
                        jwt.getClaimAsString("correo")
                ));
    }

    @GetMapping
    public ResponseEntity<List<ProductoRespuestaDto>> consultarTodos(
            @AuthenticationPrincipal Jwt jwt
    ) {
        if (esAdministrador(jwt)) {
            return ResponseEntity.ok(
                    productoService.consultarTodos()
            );
        }

        return ResponseEntity.ok(
                productoService.consultarActivos()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoRespuestaDto> consultarPorId(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        ProductoRespuestaDto producto =
                productoService.consultarPorId(id);

        if (!esAdministrador(jwt) && !producto.activo()) {
            throw new RecursoNoEncontradoException(
                    "Producto no encontrado"
            );
        }

        return ResponseEntity.ok(producto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoRespuestaDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoSolicitudDto dto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                productoService.actualizar(
                        id,
                        dto,
                        jwt.getClaimAsString("correo")
                )
        );
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ProductoRespuestaDto> cambiarEstado(
            @PathVariable Long id,
            @RequestParam boolean activo,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                productoService.cambiarEstado(
                        id,
                        activo,
                        jwt.getClaimAsString("correo")
                )
        );
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ProductoRespuestaDto>> buscar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) BigDecimal precioMinimo,
            @RequestParam(required = false) BigDecimal precioMaximo,
            @RequestParam(required = false) Boolean activo,
            @AuthenticationPrincipal Jwt jwt
    ) {
        if (!esAdministrador(jwt)) {
            activo = true;
        }

        return ResponseEntity.ok(
                productoService.buscar(
                        nombre,
                        codigo,
                        categoria,
                        precioMinimo,
                        precioMaximo,
                        activo
                )
        );
    }

    private boolean esAdministrador(Jwt jwt) {

        return "ADMINISTRADOR".equals(
                jwt.getClaimAsString("rol")
        );
    }
}