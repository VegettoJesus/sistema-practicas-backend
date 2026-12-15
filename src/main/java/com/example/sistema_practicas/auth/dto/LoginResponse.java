package com.example.sistema_practicas.auth.dto;

import java.util.List;

public record LoginResponse(String token, String email, List<String> roles) {}
