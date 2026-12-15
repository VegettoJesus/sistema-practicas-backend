package com.example.sistema_practicas.auth;

import com.example.sistema_practicas.auth.dto.LoginRequest;
import com.example.sistema_practicas.auth.dto.LoginResponse;
import com.example.sistema_practicas.auth.dto.RegisterRequest;
import com.example.sistema_practicas.entity.Rol;
import com.example.sistema_practicas.entity.Usuario;
import com.example.sistema_practicas.repository.RolRepository;
import com.example.sistema_practicas.repository.UsuarioRepository;
import com.example.sistema_practicas.security.JwtService;
import com.example.sistema_practicas.security.UserDetailsServiceImpl;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Predicate;

@Service
@RequiredArgsConstructor
public class AuthService {

    /** Rol que NO puede entrar al portal staff. */
    private static final String ROL_PRACTICANTE = "PRACTICANTE";

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserDetailsServiceImpl userDetailsService;

    /**
     * Portal "staff".
     * Acepta CUALQUIER rol excepto PRACTICANTE.
     * Los roles nuevos (JEFE, COORDINADOR, RRHH, TUTOR, ...) entran
     * automáticamente sin tocar este método.
     */
    public LoginResponse loginStaff(LoginRequest request) {
        return autenticar(request, roles ->
                roles.stream().anyMatch(r -> !r.equals("ROLE_" + ROL_PRACTICANTE))
        );
    }

    /**
     * Portal "practicante".
     * Solo acepta PRACTICANTE.
     */
    public LoginResponse loginPracticante(LoginRequest request) {
        return autenticar(request, roles ->
                roles.contains("ROLE_" + ROL_PRACTICANTE)
        );
    }

    /**
     * Núcleo común:
     *  1) Valida credenciales (BadCredentialsException si fallan).
     *  2) Carga el usuario.
     *  3) Aplica la regla del portal (Predicate<List<String>>).
     *  4) Genera el token.
     */
    private LoginResponse autenticar(LoginRequest request, Predicate<List<String>> validadorPortal) {
        // 1) Autenticar credenciales
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        // 2) Cargar UserDetails
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.email());

        // 3) Comprobar acceso al portal correspondiente
        List<String> roles = userDetails.getAuthorities().stream()
                .map(Object::toString)   // "ROLE_ADMIN", "ROLE_PRACTICANTE", ...
                .toList();

        if (!validadorPortal.test(roles)) {
            throw new AccessDeniedException("No tiene acceso a este portal");
        }

        // 4) Generar token
        String token = jwtService.generateToken(userDetails);
        return new LoginResponse(token, request.email(), roles);
    }

    @Transactional
    public void register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email ya registrado");
        }

        Rol rolPracticante = rolRepository.findByNombreIgnoreCase(ROL_PRACTICANTE)
                .orElseThrow(() -> new IllegalStateException("Rol PRACTICANTE no configurado"));

        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido().trim());
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setNumeroDocumento(request.numeroDocumento());
        usuario.setTelefono(request.telefono());
        usuario.setActivo(true);
        usuario.getRoles().add(rolPracticante);

        usuarioRepository.save(usuario);
    }
}