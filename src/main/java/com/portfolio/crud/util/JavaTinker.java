package com.portfolio.crud.util;

import com.portfolio.crud.model.Product;
import com.portfolio.crud.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Classe para testar código específico - Similar ao php artisan tinker
 * 
 * Esta classe executa automaticamente quando a aplicação inicia
 * Equivale ao tinker do Laravel para testar código rapidamente
 * 
 * Para desabilitar, comente a anotação @Component
 */
@Component
public class JavaTinker implements CommandLineRunner {
    
    @Autowired
    private ProductService productService;
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n🧪 ===== JAVA TINKER (Similar ao Laravel Tinker) =====");
        
        // Teste 1: Contar produtos
        long totalProducts = productService.findAll().size();
        System.out.println("📊 Total de produtos: " + totalProducts);
        
        // Teste 2: Buscar por categoria
        var eletronicos = productService.findByCategory("Eletrônicos");
        System.out.println("💻 Produtos eletrônicos: " + eletronicos.size());
        
        // Teste 3: Primeiro produto
        if (!productService.findAll().isEmpty()) {
            Product primeiro = productService.findAll().get(0);
            System.out.println("🥇 Primeiro produto: " + primeiro.getName() + " - R$ " + primeiro.getPrice());
        }
        
        // Teste 4: Produtos em estoque
        var emEstoque = productService.findInStock();
        System.out.println("📦 Produtos em estoque: " + emEstoque.size());
        
        System.out.println("🧪 ===== FIM DO JAVA TINKER =====\n");
    }
}