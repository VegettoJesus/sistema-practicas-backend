package com.example.sistema_practicas.config;

import com.example.sistema_practicas.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity  // habilita @PreAuthorize
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) -> {
                            res.setStatus(401);
                            res.setContentType("application/json");
                            res.getWriter().write("""
                    {"status":401,"error":"Unauthorized","message":"Token inválido o no enviado","path":"%s"}
                    """.formatted(req.getRequestURI()));
                        })
                        .accessDeniedHandler((req, res, e) -> {
                            res.setStatus(403);
                            res.setContentType("application/json");
                            res.getWriter().write("""
                    {"status":403,"error":"Forbidden","message":"No tiene los permisos necesarios para acceder a este recurso.","path":"%s"}
                    """.formatted(req.getRequestURI()));
                        })
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/usuarios/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/roles/**").authenticated()
                        .requestMatchers("/api/roles/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/universidades/**").authenticated()
                        .requestMatchers("/api/universidades/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/areas/**").authenticated()
                        .requestMatchers("/api/areas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,  "/api/asistencias/resumen").hasRole("PRACTICANTE")
                        .requestMatchers(HttpMethod.GET,  "/api/asistencias/hoy").hasRole("PRACTICANTE")
                        .requestMatchers(HttpMethod.POST, "/api/asistencias/marcar").hasRole("PRACTICANTE")
                        .requestMatchers(HttpMethod.GET,  "/api/asistencias/mis-asistencias").hasRole("PRACTICANTE")
                        .requestMatchers(HttpMethod.GET,  "/api/asistencias/*/historial").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET,  "/api/asistencias/**").authenticated().requestMatchers("/api/asistencias/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET, "/api/asistencias/preview/**")
                        .hasAnyRole("ADMIN","RRHH","SUPERVISOR")
                        .requestMatchers(HttpMethod.GET, "/api/practicantes/**").hasAnyRole("ADMIN", "RRHH", "PRACTICANTE", "SUPERVISOR")
                        .requestMatchers("/api/practicantes/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET, "/api/carreras/**").authenticated()
                        .requestMatchers("/api/carreras/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/calendario/**").authenticated()
                        .requestMatchers("/api/calendario/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/feriados/**").authenticated()
                        .requestMatchers("/api/feriados/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/criterios-evaluacion/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR", "PRACTICANTE")
                        .requestMatchers("/api/criterios-evaluacion/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET, "/api/objetivos/**")
                        .hasAnyRole("ADMIN", "RRHH", "SUPERVISOR", "PRACTICANTE")
                        .requestMatchers(HttpMethod.POST, "/api/objetivos/*/comentarios")
                        .hasAnyRole("ADMIN", "RRHH", "SUPERVISOR", "PRACTICANTE")
                        .requestMatchers(HttpMethod.POST, "/api/objetivos/*/archivos")
                        .hasAnyRole("ADMIN", "RRHH", "SUPERVISOR", "PRACTICANTE")
                        .requestMatchers(HttpMethod.PATCH, "/api/objetivos/*/checklist/**")
                        .hasAnyRole("ADMIN", "SUPERVISOR", "PRACTICANTE")
                        .requestMatchers(HttpMethod.POST, "/api/objetivos/*/calificar")
                        .hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/objetivos/*")
                        .hasAnyRole("ADMIN", "SUPERVISOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/objetivos/*/archivos/**")
                        .hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers("/api/objetivos/**")
                        .hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.PUT, "/api/objetivos/*/archivos/*/replace")
                        .hasAnyRole("ADMIN", "RRHH", "SUPERVISOR", "PRACTICANTE")
                        .requestMatchers(HttpMethod.GET, "/api/objetivos/preview/**")
                        .hasAnyRole("ADMIN","RRHH","SUPERVISOR")
                        .requestMatchers(HttpMethod.GET, "/api/tipos-documentos/**").authenticated()
                        .requestMatchers("/api/tipos-documentos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/periodos/**").authenticated()
                        .requestMatchers("/api/periodos/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET, "/api/documentos-practicante/**").hasAnyRole("ADMIN", "RRHH", "PRACTICANTE")
                        .requestMatchers("/api/documentos-practicante/**").hasAnyRole("ADMIN", "RRHH", "PRACTICANTE")
                        .requestMatchers(HttpMethod.GET,    "/api/practicante-periodos/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.POST,   "/api/practicante-periodos/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/practicante-periodos/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET, "/api/horarios/mis-horarios").hasRole("PRACTICANTE")
                        .requestMatchers(HttpMethod.GET, "/api/horarios/mis-horarios/hoy").hasRole("PRACTICANTE")
                        .requestMatchers(HttpMethod.GET, "/api/horarios/**").hasAnyRole("ADMIN", "RRHH", "PRACTICANTE", "SUPERVISOR")
                        .requestMatchers("/api/horarios/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET, "/api/horarios-excepciones/mis-excepciones").hasRole("PRACTICANTE")
                        .requestMatchers(HttpMethod.GET, "/api/horarios-excepciones/mis-excepciones/hoy").hasRole("PRACTICANTE")
                        .requestMatchers(HttpMethod.GET, "/api/horarios-excepciones/**").hasAnyRole("ADMIN", "RRHH", "PRACTICANTE", "SUPERVISOR")
                        .requestMatchers("/api/horarios-excepciones/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET,  "/api/justificaciones/mis-justificaciones").hasRole("PRACTICANTE")
                        .requestMatchers(HttpMethod.GET,  "/api/justificaciones/pendientes").hasAnyRole("ADMIN", "RRHH")
                        .requestMatchers(HttpMethod.GET,  "/api/justificaciones/**").hasAnyRole("ADMIN", "RRHH", "PRACTICANTE", "SUPERVISOR")
                        .requestMatchers(HttpMethod.POST, "/api/justificaciones/*/aprobar").hasAnyRole("ADMIN", "RRHH")
                        .requestMatchers(HttpMethod.POST, "/api/justificaciones/*/rechazar").hasAnyRole("ADMIN", "RRHH")
                        .requestMatchers(HttpMethod.POST, "/api/justificaciones").hasAnyRole("ADMIN", "RRHH", "PRACTICANTE", "SUPERVISOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/justificaciones/**").hasAnyRole("ADMIN", "RRHH", "PRACTICANTE", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET,  "/api/evaluaciones/*/notas/promedio").hasAnyRole("ADMIN", "RRHH", "PRACTICANTE", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET,  "/api/evaluaciones/*/notas").hasAnyRole("ADMIN", "RRHH", "PRACTICANTE", "SUPERVISOR")
                        .requestMatchers(HttpMethod.POST, "/api/evaluaciones/*/notas/bulk").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.POST, "/api/evaluaciones/*/notas").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET,    "/api/notas/**").hasAnyRole("ADMIN", "RRHH", "PRACTICANTE", "SUPERVISOR")
                        .requestMatchers(HttpMethod.PUT,    "/api/notas/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/notas/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET,  "/api/evaluaciones/mis-evaluaciones").hasRole("PRACTICANTE")
                        .requestMatchers(HttpMethod.GET,  "/api/evaluaciones/mis-evaluaciones-como-evaluador").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET,  "/api/evaluaciones/**").hasAnyRole("ADMIN", "RRHH", "PRACTICANTE", "SUPERVISOR")
                        .requestMatchers(HttpMethod.POST, "/api/evaluaciones/*/finalizar").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.POST, "/api/evaluaciones/*/anular").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.POST, "/api/evaluaciones").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.PUT,  "/api/evaluaciones/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/evaluaciones/**").hasAnyRole("ADMIN", "SUPERVISOR")
                        .requestMatchers(HttpMethod.GET, "/api/certificados/**").hasAnyRole("ADMIN", "RRHH", "PRACTICANTE", "SUPERVISOR")
                        .requestMatchers("/api/certificados/**").hasAnyRole("ADMIN", "RRHH", "SUPERVISOR")
                        .requestMatchers("/api/notificaciones/**").authenticated()
                        .requestMatchers("/uploads/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/institutos/**").authenticated()
                        .requestMatchers("/api/institutos/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}