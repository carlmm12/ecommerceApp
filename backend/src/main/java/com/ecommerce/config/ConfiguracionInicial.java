package com.ecommerce.config;

import com.ecommerce.entity.Usuario;
import com.ecommerce.entity.Rol;
import com.ecommerce.entity.Promocion;
import com.ecommerce.repository.UsuarioRepository;
import com.ecommerce.repository.PromocionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class ConfiguracionInicial implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PromocionRepository promocionRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.correo}")
    private String correoAdministrador;

    @Value("${app.admin.contrasena}")
    private String contrasenaAdministrador;

    @Override
    @Transactional
    public void run(String... args) {

        crearAdministrador();
        crearPromocion();
    }

    private void crearAdministrador() {

        String correo = correoAdministrador
                .trim()
                .toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByCorreo(correo)) {
            return;
        }

        Usuario administrador = new Usuario();

        administrador.setNombre("Administrador");
        administrador.setCorreo(correo);
        administrador.setContrasena(
                passwordEncoder.encode(contrasenaAdministrador)
        );
        administrador.setRol(Rol.ADMINISTRADOR);
        administrador.setActivo(true);

        usuarioRepository.save(administrador);
    }

    private void crearPromocion() {

        if (promocionRepository.count() > 0) {
            return;
        }

        Promocion promocion = new Promocion();

        promocion.setNombre("Promocion inicial");
        promocion.setHoraInicio(LocalTime.of(8, 0));
        promocion.setHoraFin(LocalTime.of(18, 0));

        promocion.setDescuentoNormal(
                new BigDecimal("10.00")
        );

        promocion.setDescuentoAleatorio(
                new BigDecimal("50.00")
        );

        promocion.setDescuentoFrecuente(
                new BigDecimal("5.00")
        );

        promocion.setMinimoComprasFrecuente(5);
        promocion.setActivo(true);

        promocionRepository.save(promocion);
    }
}