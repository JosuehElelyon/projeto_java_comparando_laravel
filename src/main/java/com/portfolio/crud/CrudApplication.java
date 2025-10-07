package com.portfolio.crud;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicação - Similar ao arquivo app.php do Laravel
 * 
 * @SpringBootApplication é equivalente a uma combinação de:
 * - @Configuration (configuração da aplicação)
 * - @EnableAutoConfiguration (configuração automática)
 * - @ComponentScan (escaneamento de componentes)
 * 
 * Esta é a porta de entrada da nossa aplicação Spring Boot
 */
@SpringBootApplication
public class CrudApplication {
    
    /**
     * Método main - ponto de entrada da aplicação
     * Similar ao comando "php artisan serve" do Laravel
     */
    public static void main(String[] args) {
        SpringApplication.run(CrudApplication.class, args);
        System.out.println("🚀 Aplicação iniciada com sucesso!");
        System.out.println("📍 Acesse: http://localhost:8080");
        System.out.println("💡 Console H2: http://localhost:8080/h2-console");
    }
}