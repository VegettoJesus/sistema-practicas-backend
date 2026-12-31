package com.example.sistema_practicas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SistemaPracticasApplication {

	public static void main(String[] args) {
		SpringApplication.run(SistemaPracticasApplication.class, args);
	}

}
