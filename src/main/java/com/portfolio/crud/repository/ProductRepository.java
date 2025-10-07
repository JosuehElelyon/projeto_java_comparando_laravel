package com.portfolio.crud.repository;

import com.portfolio.crud.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository para Product - Similar ao Eloquent ORM do Laravel
 * 
 * Comparação Laravel vs Spring Boot:
 * 
 * Laravel: Product::all()
 * Spring Boot: productRepository.findAll()
 * 
 * Laravel: Product::find($id)
 * Spring Boot: productRepository.findById(id)
 * 
 * Laravel: Product::where('category', $category)->get()
 * Spring Boot: productRepository.findByCategory(category)
 * 
 * Laravel: Product::where('name', 'like', '%' . $search . '%')->get()
 * Spring Boot: productRepository.findByNameContainingIgnoreCase(search)
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Método equivalente ao: Product::where('category', $category)->get()
    List<Product> findByCategory(String category);
    
    // Equivalente ao: Product::where('name', 'like', '%' . $search . '%')->get()
    List<Product> findByNameContainingIgnoreCase(String name);
    
    // Equivalente ao: Product::where('price', '>=', $minPrice)->where('price', '<=', $maxPrice)->get()
    List<Product> findByPriceBetween(Double minPrice, Double maxPrice);
    
    // Equivalente ao: Product::where('quantity', '>', 0)->get()
    List<Product> findByQuantityGreaterThan(Integer quantity);
    
    // Query customizada - similar ao DB::raw() do Laravel
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:search% OR p.description LIKE %:search%")
    List<Product> searchByNameOrDescription(@Param("search") String search);
    
    // Query nativa - equivalente ao DB::select() do Laravel
    @Query(value = "SELECT * FROM products WHERE price > :price ORDER BY price ASC", nativeQuery = true)
    List<Product> findProductsAbovePrice(@Param("price") Double price);
    
    // Contagem - equivalente ao Product::where('category', $category)->count()
    Long countByCategory(String category);
    
    // Verificar existência - equivalente ao Product::where('name', $name)->exists()
    boolean existsByName(String name);
    
    // Buscar por múltiplas categorias - equivalente ao Product::whereIn('category', $categories)->get()
    List<Product> findByCategoryIn(List<String> categories);
    
    // Ordenação - equivalente ao Product::orderBy('name', 'asc')->get()
    List<Product> findAllByOrderByNameAsc();
    
    // Top produtos por preço - equivalente ao Product::orderBy('price', 'desc')->limit(5)->get()
    List<Product> findTop5ByOrderByPriceDesc();
}