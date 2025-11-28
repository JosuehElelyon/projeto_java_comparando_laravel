package com.portfolio.crud.validation;

import com.portfolio.crud.model.Product;
import org.springframework.stereotype.Component;

/**
 * Validador de Estoque - Implementação específica
 */
@Component
public class StockValidator implements ProductValidator {
    @Override
    public void validate(Product product) {
        if (product.getQuantity() == null) {
            // Regra default que estava "hardcoded" no Service, agora explícita aqui
            // Porém, como a interface é void, vamos assumir que o setter deve ser chamado antes
            // ou lançamos exceção.
            // Para manter compatibilidade com o comportamento anterior (auto-fix),
            // idealmente deveríamos ter um "Enricher" ou fazer o set no Service antes de validar.
            // Aqui vamos apenas validar.
            return;
        }

        if (product.getQuantity() < 0) {
            throw new IllegalArgumentException("Estoque não pode ser negativo");
        }

        // Regra complexa: Não pode ter mais de 1000 unidades de produtos muito caros
        if (product.getPrice() != null && product.getPrice() > 10000 && product.getQuantity() > 1000) {
            throw new IllegalArgumentException("Produtos de alto valor não podem ter estoque superior a 1000");
        }
    }
}
