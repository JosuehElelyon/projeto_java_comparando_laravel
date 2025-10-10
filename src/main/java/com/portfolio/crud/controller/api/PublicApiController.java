package com.portfolio.crud.controller.api;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.portfolio.crud.dto.ProductPublicDTO;
import com.portfolio.crud.dto.UserPublicDTO;
import com.portfolio.crud.model.Product;
import com.portfolio.crud.model.User;
import com.portfolio.crud.repository.ProductRepository;
import com.portfolio.crud.repository.UserRepository;

/**
 * 🌐 REST API Pública - Consulta de Dados
 * 
 * 📚 COMPARAÇÃO LARAVEL VS SPRING BOOT:
 * 
 * ════════════════════════════════════════════════════════════════
 * LARAVEL (routes/api.php):
 * ════════════════════════════════════════════════════════════════
 * Route::get('/users', function() {
 *     return User::select('name', 'email')->get();
 * });
 * 
 * Route::get('/products', function() {
 *     return Product::all();
 * });
 * ════════════════════════════════════════════════════════════════
 * 
 * ════════════════════════════════════════════════════════════════
 * SPRING BOOT (Este arquivo):
 * ════════════════════════════════════════════════════════════════
 * @GetMapping("/users")
 * public ResponseEntity<List<UserPublicDTO>> getUsers() {
 *     return ResponseEntity.ok(users);
 * }
 * ════════════════════════════════════════════════════════════════
 * 
 * 🔑 CONCEITOS IMPORTANTES:
 * 
 * 1️⃣ @RestController = Retorna JSON (não HTML)
 *    - Laravel: return response()->json()
 *    - Spring Boot: @RestController faz isso automaticamente
 * 
 * 2️⃣ @RequestMapping("/api/public") = Prefixo da rota
 *    - Laravel: Route::prefix('api/public')
 *    - Spring Boot: @RequestMapping("/api/public")
 * 
 * 3️⃣ ResponseEntity = Controle total da resposta HTTP
 *    - Laravel: return response()->json($data, 200)
 *    - Spring Boot: ResponseEntity.ok($data)
 * 
 * 4️⃣ DTO (Data Transfer Object) = Objeto para transferir dados
 *    - Laravel: Resource classes (UserResource)
 *    - Spring Boot: DTO classes (UserPublicDTO)
 *    - ✅ Vantagem: Esconde campos sensíveis (senha, tokens)
 */
@RestController
@RequestMapping("/api/public")
public class PublicApiController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    /**
     * 📋 API 1: Listar Usuários Públicos
     * 
     * 🌐 Endpoint: GET /api/public/users
     * 
     * 📤 Retorna: Lista com nome e email de todos os usuários
     * 
     * 🔒 Segurança: NÃO retorna senha, tokens, ou dados sensíveis
     * 
     * ════════════════════════════════════════════════════════════════
     * EXEMPLO DE RESPOSTA JSON:
     * ════════════════════════════════════════════════════════════════
     * [
     *   {
     *     "id": 1,
     *     "name": "João Silva",
     *     "email": "joao@example.com"
     *   },
     *   {
     *     "id": 2,
     *     "name": "Maria Santos",
     *     "email": "maria@example.com"
     *   }
     * ]
     * ════════════════════════════════════════════════════════════════
     * 
     * 💡 COMPARAÇÃO LARAVEL:
     * Route::get('/api/users', function() {
     *     return UserResource::collection(User::all());
     * });
     */
    @GetMapping("/users")
    public ResponseEntity<List<UserPublicDTO>> getUsers() {
        // 1️⃣ Buscar todos os usuários do banco
        List<User> users = userRepository.findAll();
        
        // 2️⃣ Converter para DTO (esconde dados sensíveis)
        List<UserPublicDTO> userDTOs = users.stream()
            .map(user -> new UserPublicDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
            ))
            .collect(Collectors.toList());
        
        // 3️⃣ Retornar resposta HTTP 200 OK com os dados
        return ResponseEntity.ok(userDTOs);
    }
    
    /**
     * 🛒 API 2: Listar Produtos Públicos
     * 
     * 🌐 Endpoint: GET /api/public/products
     * 
     * 📤 Retorna: Lista completa de produtos com todas as informações
     * 
     * ════════════════════════════════════════════════════════════════
     * EXEMPLO DE RESPOSTA JSON:
     * ════════════════════════════════════════════════════════════════
     * [
     *   {
     *     "id": 1,
     *     "name": "Smartphone Samsung Galaxy S23",
     *     "description": "Smartphone premium com câmera de 50MP",
     *     "price": 2999.99,
     *     "quantity": 15,
     *     "category": "ELETRONICOS",
     *     "imagePath": "products/1699999999999_smartphone.jpg"
     *   },
     *   {
     *     "id": 2,
     *     "name": "Notebook Dell Inspiron",
     *     "description": "Notebook com Intel i5 e 8GB RAM",
     *     "price": 3499.99,
     *     "quantity": 8,
     *     "category": "INFORMATICA",
     *     "imagePath": "products/1699999999998_notebook.jpg"
     *   }
     * ]
     * ════════════════════════════════════════════════════════════════
     * 
     * 💡 COMPARAÇÃO LARAVEL:
     * Route::get('/api/products', function() {
     *     return ProductResource::collection(Product::all());
     * });
     */
    @GetMapping("/products")
    public ResponseEntity<List<ProductPublicDTO>> getProducts() {
        // 1️⃣ Buscar todos os produtos do banco
        List<Product> products = productRepository.findAll();
        
        // 2️⃣ Converter para DTO (formata os dados + imagePath)
        List<ProductPublicDTO> productDTOs = products.stream()
            .map(product -> new ProductPublicDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getQuantity(),
                product.getCategory(),
                product.getImagePath() // 🖼️ Caminho da imagem do produto
            ))
            .collect(Collectors.toList());
        
        // 3️⃣ Retornar resposta HTTP 200 OK com os dados
        return ResponseEntity.ok(productDTOs);
    }
    
    /**
     * 📊 API 3: Estatísticas Gerais
     * 
     * 🌐 Endpoint: GET /api/public/stats
     * 
     * 📤 Retorna: Estatísticas do sistema
     * 
     * ════════════════════════════════════════════════════════════════
     * EXEMPLO DE RESPOSTA JSON:
     * ════════════════════════════════════════════════════════════════
     * {
     *   "totalUsers": 5,
     *   "totalProducts": 10,
     *   "message": "Java CRUD Portfolio - Public API"
     * }
     * ════════════════════════════════════════════════════════════════
     */
    @GetMapping("/stats")
    public ResponseEntity<PublicStatsDTO> getStats() {
        long totalUsers = userRepository.count();
        long totalProducts = productRepository.count();
        
        PublicStatsDTO stats = new PublicStatsDTO(
            totalUsers,
            totalProducts,
            "Java CRUD Portfolio - Public API"
        );
        
        return ResponseEntity.ok(stats);
    }
    
    /**
     * 📦 DTO interno para estatísticas
     */
    record PublicStatsDTO(
        long totalUsers,
        long totalProducts,
        String message
    ) {}
}
