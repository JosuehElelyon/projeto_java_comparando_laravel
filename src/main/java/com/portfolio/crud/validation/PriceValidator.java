package com.portfolio.crud.validation;

import com.portfolio.crud.model.Product;
import org.springframework.stereotype.Component;

/**
 * Validador de Preço - Implementação específica
 *
 * SOLID: Open/Closed Principle
 * Podemos adicionar novas regras de validação (novas classes) sem modificar
 * o ProductService existente.
 */
@Component
public class PriceValidator implements ProductValidator {
    @Override
    public void validate(Product product) {
        if (product.getPrice() == null) {
            return; // Deixa o Bean Validation cuidar do @NotNull
        }

        // Regra de negócio: Preço máximo permitido de 1 milhão
        if (product.getPrice() > 1_000_000) {
            throw new IllegalArgumentException("O preço do produto excede o limite permitido de 1.000.000");
        }

        // Regra de negócio: Preço não pode ser maior que 5000 se categoria for "Acessórios"
        if ("Acessórios".equalsIgnoreCase(product.getCategory()) && product.getPrice() > 5000) {
            throw new IllegalArgumentException("Acessórios não podem custar mais que 5000");
        }
    }
}
