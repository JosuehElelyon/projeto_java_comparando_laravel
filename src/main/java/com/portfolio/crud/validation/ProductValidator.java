package com.portfolio.crud.validation;

import com.portfolio.crud.model.Product;

/**
 * Interface para Validação de Produtos - Princípio SOLID (SRP e OCP)
 *
 * Comparação Laravel:
 * Isso é similar a criar uma interface de validação customizada ou
 * usar Contracts no Laravel.
 *
 * Exemplo Laravel:
 * interface ProductValidator {
 *     public function validate(Product $product): void;
 * }
 */
public interface ProductValidator {
    /**
     * Valida uma regra específica para o produto.
     * @param product O produto a ser validado
     * @throws IllegalArgumentException se a validação falhar
     */
    void validate(Product product);
}
