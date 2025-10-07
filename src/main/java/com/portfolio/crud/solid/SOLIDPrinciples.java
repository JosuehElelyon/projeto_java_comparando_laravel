package com.portfolio.crud.solid;

import java.util.List;
import java.util.Optional;

import com.portfolio.crud.model.Product;

/**
 * Demonstração dos Princípios SOLID no projeto CRUD
 * Paralelo Laravel: SOLID principles aplicados em Controllers/Services
 * 
 * SOLID = 5 princípios fundamentais da POO
 * Laravel segue SOLID naturalmente através da arquitetura MVC
 */

// =====================================================
// S - SINGLE RESPONSIBILITY PRINCIPLE (SRP)
// =====================================================

/**
 * ❌ VIOLAÇÃO DO SRP - Classe faz muitas coisas
 * Similar a um Controller "gordo" no Laravel que faz tudo
 */
//@Service  // COMENTADO PARA DEMO
class ProductServiceRuim {
    // ❌ Múltiplas responsabilidades em uma classe
    public void salvarProduto(Product produto) {
        // Validação
        if (produto.getName() == null) throw new RuntimeException("Nome obrigatório");
        
        // Salvamento no banco
        System.out.println("Salvando no banco...");
        
        // Envio de email
        System.out.println("Enviando email...");
        
        // Log de auditoria
        System.out.println("Registrando auditoria...");
        
        // Invalidação de cache
        System.out.println("Invalidando cache...");
    }
}

/**
 * ✅ APLICAÇÃO CORRETA DO SRP - Cada classe uma responsabilidade
 * Similar à separação de concerns no Laravel (Validation, Mail, Log, Cache)
 */
interface ProductValidator {
    void validate(Product product);
}

interface ProductRepository {
    void save(Product product);
}

interface EmailService {
    void sendProductCreatedEmail(Product product);
}

interface AuditService {
    void logProductCreation(Product product);
}

interface CacheService {
    void invalidateProductCache();
}

//@Service  // COMENTADO TEMPORARIAMENTE PARA NÃO INTERFERIR COM DEMO
class ProductServiceBom {
    private final ProductValidator validator;
    private final ProductRepository repository;
    private final EmailService emailService;
    private final AuditService auditService;
    private final CacheService cacheService;
    
    public ProductServiceBom(ProductValidator validator, ProductRepository repository,
                            EmailService emailService, AuditService auditService,
                            CacheService cacheService) {
        this.validator = validator;
        this.repository = repository;
        this.emailService = emailService;
        this.auditService = auditService;
        this.cacheService = cacheService;
    }
    
    public void salvarProduto(Product produto) {
        validator.validate(produto);        // Uma responsabilidade
        repository.save(produto);           // Uma responsabilidade  
        emailService.sendProductCreatedEmail(produto);  // Uma responsabilidade
        auditService.logProductCreation(produto);       // Uma responsabilidade
        cacheService.invalidateProductCache();          // Uma responsabilidade
    }
}

// =====================================================
// O - OPEN/CLOSED PRINCIPLE (OCP)
// =====================================================

/**
 * ✅ Aberto para extensão, fechado para modificação
 * Similar aos Service Providers do Laravel
 */
abstract class ProductProcessor {
    // Template method - não muda
    public final void processProduct(Product product) {
        validate(product);
        executeSpecificProcessing(product);
        logProcessing(product);
    }
    
    protected abstract void executeSpecificProcessing(Product product);
    
    private void validate(Product product) {
        System.out.println("Validando produto...");
    }
    
    private void logProcessing(Product product) {
        System.out.println("Logging processamento...");
    }
}

// Extensões sem modificar a classe base
class EmailProductProcessor extends ProductProcessor {
    @Override
    protected void executeSpecificProcessing(Product product) {
        System.out.println("Enviando email para produto: " + product.getName());
    }
}

class SmsProductProcessor extends ProductProcessor {
    @Override
    protected void executeSpecificProcessing(Product product) {
        System.out.println("Enviando SMS para produto: " + product.getName());
    }
}

// =====================================================
// L - LISKOV SUBSTITUTION PRINCIPLE (LSP)
// =====================================================

/**
 * ✅ Subclasses devem ser substituíveis pelas classes pai
 * Similar ao polimorfismo em Eloquent Models
 */
interface PaymentProcessor {
    boolean processPayment(double amount);
}

class CreditCardProcessor implements PaymentProcessor {
    @Override
    public boolean processPayment(double amount) {
        if (amount <= 0) return false;
        System.out.println("Processando cartão de crédito: R$ " + amount);
        return true;
    }
}

class PixProcessor implements PaymentProcessor {
    @Override
    public boolean processPayment(double amount) {
        if (amount <= 0) return false;
        System.out.println("Processando PIX: R$ " + amount);
        return true;
    }
}

// Ambas implementações são substituíveis
//@Service  // COMENTADO PARA DEMO
class OrderService {
    public boolean processOrder(double amount, PaymentProcessor processor) {
        // Funciona com qualquer implementação (LSP)
        return processor.processPayment(amount);
    }
}

// =====================================================
// I - INTERFACE SEGREGATION PRINCIPLE (ISP)  
// =====================================================

/**
 * ❌ VIOLAÇÃO DO ISP - Interface muito grande
 * Similar a um Contract muito abrangente no Laravel
 */
interface ProductOperationsRuim {
    void create(Product product);
    void update(Product product);
    void delete(Long id);
    List<Product> findAll();
    Optional<Product> findById(Long id);
    void sendEmail(Product product);      // Nem todos precisam
    void generateReport(Product product); // Nem todos precisam
    void syncWithApi(Product product);    // Nem todos precisam
}

/**
 * ✅ APLICAÇÃO CORRETA DO ISP - Interfaces específicas
 * Similar a Contracts específicos no Laravel
 */
interface ProductCrudOperations {
    void create(Product product);
    void update(Product product);
    void delete(Long id);
    List<Product> findAll();
    Optional<Product> findById(Long id);
}

interface ProductNotificationOperations {
    void sendEmail(Product product);
}

interface ProductReportOperations {
    void generateReport(Product product);
}

interface ProductApiOperations {
    void syncWithApi(Product product);
}

// Classes implementam apenas o que precisam
class BasicProductService implements ProductCrudOperations {
    @Override
    public void create(Product product) { /* implementação */ }
    @Override
    public void update(Product product) { /* implementação */ }
    @Override
    public void delete(Long id) { /* implementação */ }
    @Override
    public List<Product> findAll() { return List.of(); }
    @Override
    public Optional<Product> findById(Long id) { return Optional.empty(); }
    // Não precisa implementar email, report, api
}

class AdvancedProductService implements ProductCrudOperations, ProductNotificationOperations {
    @Override
    public void create(Product product) { /* implementação */ }
    @Override
    public void update(Product product) { /* implementação */ }
    @Override
    public void delete(Long id) { /* implementação */ }
    @Override
    public List<Product> findAll() { return List.of(); }
    @Override
    public Optional<Product> findById(Long id) { return Optional.empty(); }
    @Override
    public void sendEmail(Product product) { /* implementação */ }
    // Não precisa implementar report, api
}

// =====================================================
// D - DEPENDENCY INVERSION PRINCIPLE (DIP)
// =====================================================

/**
 * ❌ VIOLAÇÃO DO DIP - Depende de implementações concretas
 * Similar a não usar Dependency Injection no Laravel
 */
class ProductControllerRuim {
    private final ProductServiceBom productService; // ❌ Depende de implementação concreta
    
    public ProductControllerRuim() {
        // ❌ Criação manual de dependências
        this.productService = new ProductServiceBom(null, null, null, null, null);
    }
}

/**
 * ✅ APLICAÇÃO CORRETA DO DIP - Depende de abstrações
 * Similar ao Service Container do Laravel
 */
interface ProductServiceInterface {
    void createProduct(Product product);
    List<Product> getAllProducts();
    Optional<Product> getProductById(Long id);
}

//@Service  // COMENTADO TEMPORARIAMENTE PARA NÃO INTERFERIR COM DEMO
class ProductControllerBom {
    private final ProductServiceInterface productService; // ✅ Depende de abstração
    
    // ✅ Dependency Injection via construtor
    public ProductControllerBom(ProductServiceInterface productService) {
        this.productService = productService;
    }
    
    public void createProduct(Product product) {
        productService.createProduct(product); // ✅ Usa abstração
    }
}

/**
 * FACTORY PATTERN para DIP
 * Similar aos Service Providers do Laravel
 */
interface ProductServiceFactory {
    ProductServiceInterface createProductService();
}

//@Service  // COMENTADO PARA DEMO
class DefaultProductServiceFactory implements ProductServiceFactory {
    @Override
    public ProductServiceInterface createProductService() {
        // Cria implementação padrão
        return new ProductServiceInterface() {
            @Override
            public void createProduct(Product product) {
                System.out.println("Criando produto: " + product.getName());
            }
            
            @Override
            public List<Product> getAllProducts() {
                return List.of();
            }
            
            @Override
            public Optional<Product> getProductById(Long id) {
                return Optional.empty();
            }
        };
    }
}

/**
 * EXEMPLO COMPLETO APLICANDO TODOS OS PRINCÍPIOS SOLID
 * Similar a uma arquitetura Laravel bem estruturada
 */
//@Service  // COMENTADO PARA DEMO
class SOLIDCompleteExample {
    
    // S - Single Responsibility: cada interface tem uma responsabilidade
    // O - Open/Closed: pode estender via novas implementações
    // L - Liskov: implementações são substituíveis
    // I - Interface Segregation: interfaces específicas
    // D - Dependency Inversion: depende de abstrações
    
    private final ProductServiceInterface productService;
    private final ProductNotificationOperations notificationService;
    
    public SOLIDCompleteExample(ProductServiceInterface productService,
                               ProductNotificationOperations notificationService) {
        this.productService = productService;
        this.notificationService = notificationService;
    }
    
    public void handleProductCreation(Product product) {
        // Usa abstrações, respeitando todos os princípios SOLID
        productService.createProduct(product);
        notificationService.sendEmail(product);
    }
}