package com.example.sistema_practicas.auth;

import com.example.sistema_practicas.auth.dto.LoginRequest;
import com.example.sistema_practicas.auth.dto.LoginResponse;
import com.example.sistema_practicas.auth.dto.RegisterRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** Portal staff: ADMIN y SUPERVISOR */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginStaff(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.loginStaff(request));
    }

    /** Portal practicante */
    @PostMapping("/login-practicante")
    public ResponseEntity<LoginResponse> loginPracticante(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.loginPracticante(request));
    }

    /** Registro público (solo crea PRACTICANTE) */
    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}