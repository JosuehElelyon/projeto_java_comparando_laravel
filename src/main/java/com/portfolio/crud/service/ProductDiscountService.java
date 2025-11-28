package com.portfolio.crud.service;

import com.portfolio.crud.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service para cálculo de descontos.
 * Exemplo de Service que encapsula Regras de Negócio (Domain Logic).
 *
 * Comparação Laravel:
 * No Laravel, isso poderia ser uma classe em App\Services\ProductDiscountService
 * ou até mesmo um "Domain Service".
 */
@Service
public class ProductDiscountService {

    /**
     * Calcula o preço final com desconto baseado em regras de negócio.
     *
     * Regras:
     * - Eletrônicos com qtd > 5: 10% desconto
     * - Livros com qtd > 3: 5% desconto
     *
     * @param product O produto a ser analisado
     * @return O preço final calculado
     */
    public Double calculateFinalPrice(Product product) {
        if (product == null || product.getPrice() == null) {
            return 0.0;
        }

        Double originalPrice = product.getPrice();
        double discountPercentage = 0.0;

        // Regra 1: Eletrônicos
        if ("Eletrônicos".equalsIgnoreCase(product.getCategory()) && product.getQuantity() > 5) {
            discountPercentage = 0.10; // 10%
        }
        // Regra 2: Livros
        else if ("Livros".equalsIgnoreCase(product.getCategory()) && product.getQuantity() > 3) {
            discountPercentage = 0.05; // 5%
        }

        double finalPrice = originalPrice * (1 - discountPercentage);

        // Arredondamento simples para 2 casas decimais
        return Math.round(finalPrice * 100.0) / 100.0;
    }
}
