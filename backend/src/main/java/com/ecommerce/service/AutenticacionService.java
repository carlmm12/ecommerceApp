package com.ecommerce.service;

import com.ecommerce.dto.autenticacion.LoginSolicitudDto;
import com.ecommerce.dto.autenticacion.LoginRespuestaDto;
import com.ecommerce.entity.Usuario;
import com.ecommerce.mapper.UsuarioMapper;
import com.ecommerce.repository.UsuarioRepository;
import com.ecommerce.security.JwtService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AutenticacionService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final AuditoriaService auditoriaService;

    @Transactional
    public LoginRespuestaDto iniciarSesion(LoginSolicitudDto dto) {

        String correo = dto.correo()
                .trim()
                .toLowerCase(Locale.ROOT);

        Authentication autenticacion =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                correo,
                                dto.contrasena()
                        )
                );

        Usuario usuario = usuarioRepository
                .findByCorreo(autenticacion.getName())
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new BadCredentialsException(
                        "Credenciales invalidas"
                ));

        String token = jwtService.generarToken(usuario);

        auditoriaService.registrar(
                usuario.getCorreo(),
                "LOGIN",
                "USUARIO",
                usuario.getId(),
                null,
                "Inicio de sesion exitoso"
        );

        return new LoginRespuestaDto(
                token,
                "Bearer",
                jwtService.obtenerTiempoExpiracion(),
                UsuarioMapper.convertirDto(usuario)
        );
    }
}