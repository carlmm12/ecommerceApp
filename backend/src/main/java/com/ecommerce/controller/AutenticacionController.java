package com.ecommerce.controller;

import com.ecommerce.dto.autenticacion.LoginSolicitudDto;
import com.ecommerce.dto.autenticacion.LoginRespuestaDto;
import com.ecommerce.dto.usuario.UsuarioRegistroDto;
import com.ecommerce.dto.usuario.UsuarioRespuestaDto;
import com.ecommerce.service.AutenticacionService;
import com.ecommerce.service.UsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AutenticacionController {

    private final AutenticacionService autenticacionService;
    private final UsuarioService usuarioService;

    @PostMapping("/login")
    public ResponseEntity<LoginRespuestaDto> iniciarSesion(
            @Valid @RequestBody LoginSolicitudDto dto
    ) {
        return ResponseEntity.ok(
                autenticacionService.iniciarSesion(dto)
        );
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioRespuestaDto> registrar(
            @Valid @RequestBody UsuarioRegistroDto dto
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(usuarioService.registrar(dto));
    }
}