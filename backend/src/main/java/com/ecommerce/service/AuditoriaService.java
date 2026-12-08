package com.ecommerce.service;

import com.ecommerce.dto.auditoria.AuditoriaRespuestaDto;
import com.ecommerce.entity.Auditoria;
import com.ecommerce.mapper.AuditoriaMapper;
import com.ecommerce.repository.AuditoriaRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;

    @Transactional
    public void registrar(
            String usuario,
            String accion,
            String entidad,
            Long entidadId,
            String valorAnterior,
            String valorNuevo
    ) {
        Auditoria auditoria = new Auditoria();

        auditoria.setUsuario(usuario);
        auditoria.setAccion(accion);
        auditoria.setEntidad(entidad);
        auditoria.setEntidadId(entidadId);
        auditoria.setValorAnterior(valorAnterior);
        auditoria.setValorNuevo(valorNuevo);

        auditoriaRepository.save(auditoria);
    }

    @Transactional(readOnly = true)
    public List<AuditoriaRespuestaDto> consultarTodas() {

        return auditoriaRepository
                .findAllByOrderByFechaCreacionDesc()
                .stream()
                .map(AuditoriaMapper::convertirDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AuditoriaRespuestaDto> consultarPorEntidad(
            String entidad,
            Long entidadId
    ) {
        return auditoriaRepository
                .findByEntidadAndEntidadIdOrderByFechaCreacionDesc(
                        entidad,
                        entidadId
                )
                .stream()
                .map(AuditoriaMapper::convertirDto)
                .toList();
    }
}