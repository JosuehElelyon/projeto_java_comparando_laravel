package com.portfolio.crud.service;

import com.portfolio.crud.model.Product;
import com.portfolio.crud.repository.ProductRepository;
import com.portfolio.crud.validation.ProductValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

/**
 * Service para Product - Similar aos Services do Laravel
 * 
 * Esta camada contém a lógica de negócio da aplicação.
 * No Laravel, você criaria um Service ou colocaria essa lógica nos Controllers.
 * 
 * Vantagens da camada Service:
 * - Reutilização de código
 * - Separação de responsabilidades
 * - Facilita testes unitários
 * - Lógica de negócio centralizada
 */
@Service
public class ProductService {
    
    // Injeção de dependência - similar ao Laravel Service Container
    @Autowired
    private ProductRepository productRepository;

    // SOLID: Injeção de dependência de uma lista de validadores (Open/Closed Principle)
    // O Spring injeta automaticamente todos os Beans que implementam ProductValidator
    @Autowired
    private List<ProductValidator> validators;
    
    /**
     * Listar todos os produtos
     * Equivale ao: Product::all() do Laravel
     */
    public List<Product> findAll() {
        return productRepository.findAll();
    }
    
    /**
     * Buscar produto por ID
     * Equivale ao: Product::find($id) do Laravel
     */
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }
    
    /**
     * Salvar produto (criar ou atualizar)
     * Equivale ao: $product->save() do Laravel
     *
     * Refatorado com SOLID:
     * Agora delega as validações para classes específicas (validators).
     */
    public Product save(Product product) {
        // Regra de "Sanitização" ou Default Values (ainda pode ficar aqui ou num "Sanitizer")
        if (product.getQuantity() == null) {
            product.setQuantity(0);
        }

        // Executar todas as validações injetadas
        // Similar a rodar $request->validate() com várias rules no Laravel
        for (ProductValidator validator : validators) {
            validator.validate(product);
        }
        
        return productRepository.save(product);
    }
    
    /**
     * Deletar produto por ID
     * Equivale ao: Product::destroy($id) do Laravel
     */
    public boolean deleteById(Long id) {
        try {
            if (productRepository.existsById(id)) {
                productRepository.deleteById(id);
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Buscar produtos por categoria
     * Equivale ao: Product::where('category', $category)->get()
     */
    public List<Product> findByCategory(String category) {
        return productRepository.findByCategory(category);
    }
    
    /**
     * Buscar produtos por nome (busca parcial)
     * Equivale ao: Product::where('name', 'like', '%' . $search . '%')->get()
     */
    public List<Product> searchByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }
    
    /**
     * Buscar produtos em uma faixa de preço
     * Equivale ao: Product::whereBetween('price', [$min, $max])->get()
     */
    public List<Product> findByPriceRange(Double minPrice, Double maxPrice) {
        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }
    
    /**
     * Buscar produtos em estoque
     * Equivale ao: Product::where('quantity', '>', 0)->get()
     */
    public List<Product> findInStock() {
        return productRepository.findByQuantityGreaterThan(0);
    }
    
    /**
     * Busca geral (nome ou descrição)
     * Implementa lógica de busca mais complexa
     */
    public List<Product> search(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return findAll();
        }
        return productRepository.searchByNameOrDescription(searchTerm.trim());
    }
    
    /**
     * Contar produtos por categoria
     * Equivale ao: Product::where('category', $category)->count()
     */
    public Long countByCategory(String category) {
        return productRepository.countByCategory(category);
    }
    
    /**
     * Verificar se produto existe por nome
     * Útil para validações de duplicidade
     */
    public boolean existsByName(String name) {
        return productRepository.existsByName(name);
    }
    
    /**
     * Obter categorias únicas
     * Lógica de negócio personalizada
     */
    public List<String> getUniqueCategories() {
        return findAll().stream()
                .map(Product::getCategory)
                .distinct()
                .sorted()
                .toList();
    }
    
    /**
     * Atualizar estoque
     * Lógica de negócio específica
     */
    public boolean updateStock(Long productId, Integer newQuantity) {
        Optional<Product> productOpt = findById(productId);
        if (productOpt.isPresent() && newQuantity >= 0) {
            Product product = productOpt.get();
            product.setQuantity(newQuantity);
            save(product);
            return true;
        }
        return false;
    }
    
    /**
     * Verificar se produto está em estoque
     */
    public boolean isInStock(Long productId) {
        Optional<Product> product = findById(productId);
        return product.map(p -> p.getQuantity() > 0).orElse(false);
    }
}