package com.ecommerce.service;

import com.ecommerce.dto.usuario.UsuarioRegistroDto;
import com.ecommerce.dto.usuario.UsuarioActualizacionDto;
import com.ecommerce.dto.usuario.UsuarioRespuestaDto;
import com.ecommerce.entity.Usuario;
import com.ecommerce.entity.Rol;
import com.ecommerce.exception.ConflictoException;
import com.ecommerce.exception.RecursoNoEncontradoException;
import com.ecommerce.exception.ReglaNegocioException;
import com.ecommerce.mapper.UsuarioMapper;
import com.ecommerce.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final AuditoriaService auditoriaService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioRespuestaDto registrar(UsuarioRegistroDto dto) {

        String correo = normalizarCorreo(dto.correo());

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ConflictoException("El correo ya esta registrado");
        }

        if (dto.contrasena().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ReglaNegocioException("La contrasena supera el limite permitido");
        }

        Usuario usuario = new Usuario();

        usuario.setNombre(dto.nombre().trim());
        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(dto.contrasena()));
        usuario.setRol(Rol.CLIENTE);
        usuario.setActivo(true);

        usuarioRepository.save(usuario);

        auditoriaService.registrar(
                correo,
                "CREAR",
                "USUARIO",
                usuario.getId(),
                null,
                obtenerResumen(usuario)
        );

        return UsuarioMapper.convertirDto(usuario);
    }

    @Transactional(readOnly = true)
    public List<UsuarioRespuestaDto> consultarTodos() {

        return usuarioRepository.findAll()
                .stream()
                .map(UsuarioMapper::convertirDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioRespuestaDto consultarPorId(Long id) {

        return UsuarioMapper.convertirDto(buscarUsuario(id));
    }

    @Transactional
    public UsuarioRespuestaDto actualizar(
            Long id,
            UsuarioActualizacionDto dto,
            String responsable
    ) {
        Usuario usuario = buscarUsuario(id);

        String correo = normalizarCorreo(dto.correo());

        if (!usuario.getCorreo().equals(correo)
                && usuarioRepository.existsByCorreo(correo)) {

            throw new ConflictoException("El correo ya esta registrado");
        }

        String valorAnterior = obtenerResumen(usuario);

        usuario.setNombre(dto.nombre().trim());
        usuario.setCorreo(correo);

        usuarioRepository.save(usuario);

        auditoriaService.registrar(
                responsable,
                "ACTUALIZAR",
                "USUARIO",
                usuario.getId(),
                valorAnterior,
                obtenerResumen(usuario)
        );

        return UsuarioMapper.convertirDto(usuario);
    }

    @Transactional
    public UsuarioRespuestaDto cambiarEstado(
            Long id,
            boolean activo,
            String responsable
    ) {
        Usuario usuario = buscarUsuario(id);

        if (usuario.isActivo() == activo) {
            return UsuarioMapper.convertirDto(usuario);
        }

        if (!activo && usuario.getRol() == Rol.ADMINISTRADOR) {
            throw new ReglaNegocioException(
                    "No se permite desactivar una cuenta administradora"
            );
        }

        String valorAnterior = obtenerResumen(usuario);

        usuario.setActivo(activo);

        usuarioRepository.save(usuario);

        auditoriaService.registrar(
                responsable,
                activo ? "ACTIVAR" : "DESACTIVAR",
                "USUARIO",
                usuario.getId(),
                valorAnterior,
                obtenerResumen(usuario)
        );

        return UsuarioMapper.convertirDto(usuario);
    }

    private Usuario buscarUsuario(Long id) {

        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Usuario no encontrado con ID: " + id
                ));
    }

    private String normalizarCorreo(String correo) {

        return correo.trim().toLowerCase(Locale.ROOT);
    }

    private String obtenerResumen(Usuario usuario) {

        return UsuarioMapper.convertirDto(usuario).toString();
    }
}