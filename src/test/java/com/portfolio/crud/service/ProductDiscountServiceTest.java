package com.portfolio.crud.service;

import com.portfolio.crud.model.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * TDD - Exemplo de Teste Unitário
 *
 * Comparação Laravel vs Java:
 *
 * Laravel (PHPUnit):
 * class ProductDiscountTest extends TestCase {
 *     public function test_electronics_discount() {
 *         $service = new ProductDiscountService();
 *         $product = new Product(['category' => 'Eletrônicos', 'price' => 100, 'quantity' => 6]);
 *         $this->assertEquals(90.0, $service->calculateFinalPrice($product));
 *     }
 * }
 *
 * Java (JUnit 5):
 * Veja abaixo. Usamos @Test, assertEquals, e instanciamos a classe diretamente.
 */
class ProductDiscountServiceTest {

    @Test
    @DisplayName("Deve aplicar 10% de desconto para Eletrônicos com mais de 5 unidades")
    void shouldApplyDiscountForElectronics() {
        // Arrange (Preparação)
        ProductDiscountService service = new ProductDiscountService();
        Product product = new Product();
        product.setCategory("Eletrônicos");
        product.setPrice(100.00);
        product.setQuantity(6);

        // Act (Ação)
        Double finalPrice = service.calculateFinalPrice(product);

        // Assert (Verificação)
        assertEquals(90.00, finalPrice, 0.01, "O preço final deve ter 10% de desconto");
    }

    @Test
    @DisplayName("Não deve aplicar desconto para Eletrônicos com 5 unidades ou menos")
    void shouldNotApplyDiscountForFewElectronics() {
        ProductDiscountService service = new ProductDiscountService();
        Product product = new Product();
        product.setCategory("Eletrônicos");
        product.setPrice(100.00);
        product.setQuantity(5);

        Double finalPrice = service.calculateFinalPrice(product);

        assertEquals(100.00, finalPrice, 0.01);
    }

    @Test
    @DisplayName("Deve aplicar 5% de desconto para Livros com mais de 3 unidades")
    void shouldApplyDiscountForBooks() {
        ProductDiscountService service = new ProductDiscountService();
        Product product = new Product();
        product.setCategory("Livros");
        product.setPrice(50.00);
        product.setQuantity(4);

        // 50 - 5% = 47.5
        Double finalPrice = service.calculateFinalPrice(product);

        assertEquals(47.50, finalPrice, 0.01);
    }
}
