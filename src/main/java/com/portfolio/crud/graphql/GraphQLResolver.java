package com.portfolio.crud.graphql;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.client.RestTemplate;

import com.portfolio.crud.controller.api.ExternalApiController.ViaCepResponse;
import com.portfolio.crud.dto.ProductPublicDTO;
import com.portfolio.crud.dto.UserPublicDTO;
import com.portfolio.crud.repository.ProductRepository;
import com.portfolio.crud.repository.UserRepository;

/**
 * 🎯 GraphQL Resolver - Processa as Queries do GraphQL
 * 
 * 📚 COMPARAÇÃO LARAVEL VS SPRING BOOT:
 * 
 * ════════════════════════════════════════════════════════════════
 * LARAVEL (usando lighthouse-php/lighthouse):
 * ════════════════════════════════════════════════════════════════
 * namespace App\GraphQL\Queries;
 * 
 * class UserQuery {
 *     public function users() {
 *         return User::all();
 *     }
 *     
 *     public function user($rootValue, array $args) {
 *         return User::find($args['id']);
 *     }
 * }
 * ════════════════════════════════════════════════════════════════
 * 
 * ════════════════════════════════════════════════════════════════
 * SPRING BOOT (Este arquivo):
 * ════════════════════════════════════════════════════════════════
 * @QueryMapping
 * public List<UserPublicDTO> users() {
 *     return userRepository.findAll()
 *         .stream()
 *         .map(user -> new UserPublicDTO(...))
 *         .collect(Collectors.toList());
 * }
 * 
 * @QueryMapping
 * public UserPublicDTO user(@Argument Long id) {
 *     return userRepository.findById(id)
 *         .map(user -> new UserPublicDTO(...))
 *         .orElse(null);
 * }
 * ════════════════════════════════════════════════════════════════
 * 
 * 🔑 ANOTAÇÕES IMPORTANTES:
 * 
 * 1️⃣ @Controller = Marca como controller GraphQL
 *    - Laravel: Namespace App\GraphQL\Queries
 *    - Spring Boot: @Controller
 * 
 * 2️⃣ @QueryMapping = Mapeia método para query GraphQL
 *    - Laravel: Nome do método = nome da query
 *    - Spring Boot: @QueryMapping mapeia automaticamente
 * 
 * 3️⃣ @Argument = Captura argumento da query
 *    - Laravel: array $args['id']
 *    - Spring Boot: @Argument Long id
 * 
 * 🎯 FLUXO:
 * 
 * Cliente faz query GraphQL:
 * query { users { name email } }
 *         ↓
 * Spring procura método @QueryMapping("users")
 *         ↓
 * Método users() é executado
 *         ↓
 * Retorna List<UserPublicDTO>
 *         ↓
 * GraphQL filtra apenas campos solicitados (name, email)
 *         ↓
 * Retorna JSON para o cliente
 */
@Controller
public class GraphQLResolver {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    // ═══════════════════════════════════════════════════════════════
    // 👥 QUERIES DE USUÁRIOS
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 📋 Query: users
     * 
     * Retorna lista de todos os usuários
     * 
     * 🌐 Query GraphQL:
     * ```
     * query {
     *   users {
     *     id
     *     name
     *     email
     *   }
     * }
     * ```
     * 
     * 💡 COMPARAÇÃO COM REST:
     * REST: GET /api/public/users -> Retorna TODOS os campos
     * GraphQL: Retorna APENAS os campos solicitados na query
     */
    @QueryMapping
    public List<UserPublicDTO> users() {
        return userRepository.findAll()
            .stream()
            .map(user -> new UserPublicDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
            ))
            .collect(Collectors.toList());
    }
    
    /**
     * 🔍 Query: user(id)
     * 
     * Busca um usuário específico por ID
     * 
     * 🌐 Query GraphQL:
     * ```
     * query {
     *   user(id: 1) {
     *     name
     *     email
     *   }
     * }
     * ```
     * 
     * 💡 COMPARAÇÃO COM REST:
     * REST: GET /api/public/users/1
     * GraphQL: query { user(id: 1) { ... } }
     */
    @QueryMapping
    public UserPublicDTO user(@Argument Long id) {
        return userRepository.findById(id)
            .map(user -> new UserPublicDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
            ))
            .orElse(null);
    }
    
    // ═══════════════════════════════════════════════════════════════
    // 🛒 QUERIES DE PRODUTOS
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 📋 Query: products
     * 
     * Retorna lista de todos os produtos
     * 
     * 🌐 Query GraphQL:
     * ```
     * query {
     *   products {
     *     id
     *     name
     *     price
     *     quantity
     *   }
     * }
     * ```
     * 
     * ✅ VANTAGEM DO GRAPHQL:
     * Se você só precisa do nome e preço, pode pedir:
     * ```
     * query {
     *   products {
     *     name
     *     price
     *   }
     * }
     * ```
     * E o GraphQL NÃO vai buscar description, quantity, category!
     * Economiza banda e processamento!
     */
    @QueryMapping
    public List<ProductPublicDTO> products() {
        return productRepository.findAll()
            .stream()
            .map(product -> new ProductPublicDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getQuantity(),
                product.getCategory(),
                product.getImagePath() // 🖼️ Caminho da imagem
            ))
            .collect(Collectors.toList());
    }
    
    /**
     * 🔍 Query: product(id)
     * 
     * Busca um produto específico por ID
     * 
     * 🌐 Query GraphQL:
     * ```
     * query {
     *   product(id: 1) {
     *     name
     *     description
     *     price
     *   }
     * }
     * ```
     */
    @QueryMapping
    public ProductPublicDTO product(@Argument Long id) {
        return productRepository.findById(id)
            .map(product -> new ProductPublicDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getQuantity(),
                product.getCategory(),
                product.getImagePath() // 🖼️ Caminho da imagem
            ))
            .orElse(null);
    }
    
    /**
     * 🔍 Query: productsByCategory(category)
     * 
     * Busca produtos por categoria
     * 
     * 🌐 Query GraphQL:
     * ```
     * query {
     *   productsByCategory(category: "ELETRONICOS") {
     *     name
     *     price
     *   }
     * }
     * ```
     * 
     * 💡 COMPARAÇÃO COM REST:
     * REST: GET /api/public/products?category=ELETRONICOS
     * GraphQL: query { productsByCategory(category: "ELETRONICOS") { ... } }
     */
    @QueryMapping
    public List<ProductPublicDTO> productsByCategory(@Argument String category) {
        return productRepository.findAll()
            .stream()
            .filter(product -> product.getCategory().equalsIgnoreCase(category))
            .map(product -> new ProductPublicDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getQuantity(),
                product.getCategory(),
                product.getImagePath() // 🖼️ Caminho da imagem
            ))
            .collect(Collectors.toList());
    }
    
    // ═══════════════════════════════════════════════════════════════
    // 📍 QUERY DE ENDEREÇO (Integração ViaCEP)
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 📍 Query: address(cep)
     * 
     * Consulta endereço via CEP (integração com API ViaCEP)
     * 
     * 🌐 Query GraphQL:
     * ```
     * query {
     *   address(cep: "01310100") {
     *     logradouro
     *     bairro
     *     localidade
     *     uf
     *   }
     * }
     * ```
     * 
     * 🎯 EXEMPLO DE INTEGRAÇÃO COM API EXTERNA:
     * - GraphQL pode consumir APIs REST internas
     * - Cliente só faz 1 requisição para o GraphQL
     * - GraphQL faz a requisição REST para ViaCEP
     * - Retorna apenas os campos solicitados
     * 
     * 💡 COMPARAÇÃO COM REST:
     * REST: 
     * 1. Cliente chama: GET /api/public/cep/01310100
     * 2. API chama ViaCEP
     * 3. Retorna TODOS os campos da ViaCEP
     * 
     * GraphQL:
     * 1. Cliente chama: query { address(cep: "01310100") { logradouro, bairro } }
     * 2. API chama ViaCEP
     * 3. Retorna APENAS logradouro e bairro
     */
    @QueryMapping
    public AddressDTO address(@Argument String cep) {
        // 🧹 Limpar CEP
        String cepLimpo = cep.replaceAll("[^0-9]", "");
        
        // ✅ Validar CEP
        if (cepLimpo.length() != 8) {
            return null;
        }
        
        try {
            // 🌐 Consultar API ViaCEP
            RestTemplate restTemplate = new RestTemplate();
            String url = "https://viacep.com.br/ws/" + cepLimpo + "/json/";
            ViaCepResponse response = restTemplate.getForObject(url, ViaCepResponse.class);
            
            // 📦 Converter para DTO GraphQL
            if (response != null && response.erro() == null) {
                return new AddressDTO(
                    response.cep(),
                    response.logradouro(),
                    response.bairro(),
                    response.localidade(),
                    response.uf(),
                    response.complemento()
                );
            }
            
            return null;
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 📦 DTO para Address (endereço)
     */
    public record AddressDTO(
        String cep,
        String logradouro,
        String bairro,
        String localidade,
        String uf,
        String complemento
    ) {}
}
