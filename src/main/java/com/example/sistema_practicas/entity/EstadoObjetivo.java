package com.example.sistema_practicas.entity;

public enum EstadoObjetivo {
    INICIADO,      // 0% - recién creado
    EN_PROCESO,    // hay avance parcial
    EN_REVISION,   // practicante terminó, esperando revisión
    COMPLETADO,    // calificado y cerrado
    CANCELADO
}