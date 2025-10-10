package com.portfolio.crud.config.seeders;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.portfolio.crud.enums.Role;
import com.portfolio.crud.model.Product;
import com.portfolio.crud.model.User;
import com.portfolio.crud.repository.ProductRepository;
import com.portfolio.crud.repository.UserRepository;

/**
 * Seeder para popular o banco com dados iniciais
 * Similar ao DatabaseSeeder do Laravel
 * 
 * Paralelo Laravel:
 * - CommandLineRunner = DatabaseSeeder
 * - @Component = Service Provider
 * - run() = método call()
 */
@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseSeeder.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Executado automaticamente na inicialização da aplicação
     * Similar ao php artisan db:seed
     */
    @Override
    public void run(String... args) throws Exception {
        logger.info("🌱 Iniciando Database Seeding...");
        
        // Verificar e criar dados conforme necessário
        if (userRepository.count() == 0) {
            logger.info("👥 Nenhum usuário encontrado. Criando usuários padrão...");
            seedUsers();
        } else {
            logger.info("ℹ️ Usuários já existem no banco: {}", userRepository.count());
        }
        
        if (productRepository.count() == 0) {
            logger.info("📦 Nenhum produto encontrado. Criando produtos padrão...");
            seedProducts();
        } else {
            logger.info("ℹ️ Produtos já existem no banco: {}", productRepository.count());
        }
        
        logger.info("✅ Database Seeding verificado com sucesso!");
    }



    /**
     * Seed de usuários
     * Similar ao UserSeeder do Laravel
     */
    private void seedUsers() {
        logger.info("👥 Populando usuários...");
        
        List<User> users = Arrays.asList(
            createUser("Administrador", "admin@example.com", "admin123", Role.ADMIN),
            createUser("Gestor User", "gestor@example.com", "password", Role.GESTOR),
            createUser("Funcionario User", "funcionario@example.com", "password", Role.FUNCIONARIO)
        );

        userRepository.saveAll(users);
        logger.info("✅ {} usuários criados", users.size());
    }

    /**
     * Seed de produtos
     * Similar ao ProductSeeder do Laravel
     */
    private void seedProducts() {
        logger.info("📦 Populando produtos...");
        
        List<Product> products = Arrays.asList(
            createProduct("Smartphone Samsung Galaxy S23", 
                "Smartphone top de linha com câmera de 200MP", 
                2999.99, 15, "Eletrônicos"),
                
            createProduct("Notebook Dell Inspiron 15", 
                "Notebook para uso profissional com Intel Core i7", 
                3499.00, 8, "Eletrônicos"),
                
            createProduct("Camiseta Nike Dri-FIT", 
                "Camiseta esportiva masculina com tecnologia Dri-FIT", 
                89.90, 25, "Roupas"),
                
            createProduct("Livro Clean Code", 
                "Livro essencial sobre boas práticas de programação", 
                75.50, 12, "Livros"),
                
            createProduct("Smart TV LG 55\" 4K", 
                "Smart TV 55 polegadas com resolução 4K", 
                2199.00, 6, "Eletrônicos")
        );

        productRepository.saveAll(products);
        logger.info("✅ {} produtos criados", products.size());
    }

    /**
     * Factory method para criar usuário
     * Similar aos Factory do Laravel
     */
    private User createUser(String name, String email, String password, Role role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password)); // Criptografia BCrypt
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return user;
    }

    /**
     * Factory method para criar produto
     * Similar aos Factory do Laravel
     */
    private Product createProduct(String name, String description, Double price, 
                                Integer quantity, String category) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setCategory(category);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        return product;
    }
}