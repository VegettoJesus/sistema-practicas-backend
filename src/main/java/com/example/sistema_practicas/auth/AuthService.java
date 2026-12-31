package com.example.sistema_practicas.auth;

import com.example.sistema_practicas.auth.dto.LoginPracticanteRequest;
import com.example.sistema_practicas.auth.dto.LoginRequest;
import com.example.sistema_practicas.auth.dto.LoginResponse;
import com.example.sistema_practicas.auth.dto.RegisterRequest;
import com.example.sistema_practicas.entity.Practicante;
import com.example.sistema_practicas.entity.Rol;
import com.example.sistema_practicas.entity.Usuario;
import com.example.sistema_practicas.repository.PracticanteRepository;
import com.example.sistema_practicas.repository.RolRepository;
import com.example.sistema_practicas.repository.UsuarioRepository;
import com.example.sistema_practicas.security.JwtService;
import com.example.sistema_practicas.security.UserDetailsServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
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
    private final PracticanteRepository practicanteRepository;

    /**
     * Portal "staff".
     * Acepta CUALQUIER rol excepto PRACTICANTE.
     */
    public LoginResponse loginStaff(LoginRequest request) {
        return autenticar(request, roles ->
                roles.stream().anyMatch(r -> !r.equals("ROLE_" + ROL_PRACTICANTE))
        );
    }

    /**
     * Login del portal practicante usando código de alumno.
     * El frontend envía "20240001" y aquí normalizamos a "ALU-20240001".
     */
    @Transactional(readOnly = true)
    public LoginResponse loginPracticante(LoginPracticanteRequest request) {
        String codigo = request.codigoAlumno().trim().toUpperCase();
        String codigoCompleto = codigo.startsWith("ALU-") ? codigo : "ALU-" + codigo;

        Practicante practicante = practicanteRepository
                .findByCodigoAlumnoIgnoreCase(codigoCompleto)
                .orElseThrow(() -> new BadCredentialsException(
                        "Código de alumno o contraseña incorrectos"));

        Usuario usuario = practicante.getUsuario();
        if (usuario == null || !Boolean.TRUE.equals(usuario.getActivo())) {
            throw new BadCredentialsException("Usuario inactivo o no válido");
        }

        return autenticar(
                new LoginRequest(usuario.getEmail(), request.password()),
                roles -> roles.contains("ROLE_" + ROL_PRACTICANTE)
        );
    }

    private LoginResponse autenticar(LoginRequest request, Predicate<List<String>> validadorPortal) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.email());

        List<String> roles = userDetails.getAuthorities().stream()
                .map(Object::toString)
                .toList();

        if (!validadorPortal.test(roles)) {
            throw new AccessDeniedException("No tiene acceso a este portal");
        }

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