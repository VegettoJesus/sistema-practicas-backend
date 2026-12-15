package com.example.sistema_practicas.config;

import com.example.sistema_practicas.entity.Rol;
import com.example.sistema_practicas.entity.Usuario;
import com.example.sistema_practicas.repository.RolRepository;
import com.example.sistema_practicas.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        crearRolesSiNoExisten();
        crearAdminInicialSiNoExiste();
    }

    private void crearRolesSiNoExisten() {
        for (String nombre : List.of("ADMIN", "PRACTICANTE", "RRHH")) {
            rolRepository.findByNombreIgnoreCase(nombre).orElseGet(() -> {
                Rol rol = new Rol();
                rol.setNombre(nombre);
                rol.setDescripcion("Rol " + nombre);
                return rolRepository.save(rol);
            });
        }
    }

    private void crearAdminInicialSiNoExiste() {
        String emailAdmin = "admin@sistema.com";

        if (usuarioRepository.existsByEmailIgnoreCase(emailAdmin)) {
            return;
        }

        Rol rolAdmin = rolRepository.findByNombreIgnoreCase("ADMIN")
                .orElseThrow(() -> new IllegalStateException("Rol ADMIN no encontrado"));

        Usuario admin = new Usuario();
        admin.setNombre("Admin");
        admin.setApellido("Sistema");
        admin.setEmail(emailAdmin);
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setActivo(true);
        admin.getRoles().add(rolAdmin);

        usuarioRepository.save(admin);
    }
}