package com.portfolio.crud.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.portfolio.crud.io.IOService;
import com.portfolio.crud.service.collections.CollectionsService;
import com.portfolio.crud.service.concurrent.ConcurrentService;
import com.portfolio.crud.service.functional.FunctionalService;
import com.portfolio.crud.service.generics.GenericService;
import com.portfolio.crud.service.streams.StreamsService;

/**
 * Controller para demonstrar conceitos Java avançados
 * Paralelo Laravel: Route::get() com Controllers educativos
 */
@RestController
@RequestMapping("/api/demo")
@CrossOrigin(origins = "*")
public class DemoController {

    private final GenericService genericService;
    private final CollectionsService collectionsService;
    private final FunctionalService functionalService;
    private final StreamsService streamsService;
    private final ConcurrentService concurrentService;
    private final IOService ioService;

    @Autowired
    public DemoController(
            GenericService genericService,
            CollectionsService collectionsService,
            FunctionalService functionalService,
            StreamsService streamsService,
            ConcurrentService concurrentService,
            IOService ioService) {
        
        this.genericService = genericService;
        this.collectionsService = collectionsService;
        this.functionalService = functionalService;
        this.streamsService = streamsService;
        this.concurrentService = concurrentService;
        this.ioService = ioService;
    }

    /**
     * Demonstração de Generics
     */
    @GetMapping("/generics")
    public ResponseEntity<String> demonstrarGenerics() {
        try {
            System.out.println("\n🔧 === DEMONSTRAÇÃO GENERICS ===");
            genericService.exemploWildcards();
            return ResponseEntity.ok("✅ Demonstração de Generics concluída! Veja o console.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Erro: " + e.getMessage());
        }
    }

    /**
     * Demonstração de Collections
     */
    @GetMapping("/collections")
    public ResponseEntity<String> demonstrarCollections() {
        try {
            System.out.println("\n📦 === DEMONSTRAÇÃO COLLECTIONS ===");
            collectionsService.exemploListasBasicas();
            collectionsService.exemploMapas();
            collectionsService.exemploSets();
            collectionsService.exemploQueue();
            return ResponseEntity.ok("✅ Demonstração de Collections concluída! Veja o console.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Erro: " + e.getMessage());
        }
    }

    /**
     * Demonstração de Functional Programming
     */
    @GetMapping("/functional")
    public ResponseEntity<String> demonstrarFunctional() {
        try {
            System.out.println("\n🔗 === DEMONSTRAÇÃO FUNCTIONAL PROGRAMMING ===");
            functionalService.exemploInterfacesFuncionais();
            functionalService.exemploMethodReferences();
            return ResponseEntity.ok("✅ Demonstração de Functional Programming concluída! Veja o console.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Erro: " + e.getMessage());
        }
    }

    /**
     * Demonstração de Streams
     */
    @GetMapping("/streams")
    public ResponseEntity<String> demonstrarStreams() {
        try {
            System.out.println("\n🌊 === DEMONSTRAÇÃO STREAMS ===");
            streamsService.exemploOperacoesTerminais(java.util.List.of());
            return ResponseEntity.ok("✅ Demonstração de Streams concluída! Veja o console.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Erro: " + e.getMessage());
        }
    }

    /**
     * Demonstração de Multithreading
     */
    @GetMapping("/concurrent")
    public ResponseEntity<String> demonstrarConcurrency() {
        try {
            System.out.println("\n⚡ === DEMONSTRAÇÃO MULTITHREADING ===");
            concurrentService.exemploSynchronizedBlock();
            concurrentService.exemploReentrantLock();
            concurrentService.exemploAtomicOperations();
            return ResponseEntity.ok("✅ Demonstração de Concurrency concluída! Veja o console.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Erro: " + e.getMessage());
        }
    }

    /**
     * Demonstração de I/O Operations
     */
    @GetMapping("/io")
    public ResponseEntity<String> demonstrarIO() {
        try {
            System.out.println("\n📁 === DEMONSTRAÇÃO I/O OPERATIONS ===");
            ioService.demonstrarIOOperations();
            return ResponseEntity.ok("✅ Demonstração de I/O concluída! Veja o console e pasta storage/");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Erro: " + e.getMessage());
        }
    }

    /**
     * Executa demonstrações básicas
     */
    @GetMapping("/basic")
    public ResponseEntity<String> executarDemonstracoes() {
        try {
            System.out.println("\n🚀 === DEMONSTRAÇÕES JAVA CONCEITOS ===");
            
            // 1. Generics
            System.out.println("\n1️⃣ Generics:");
            genericService.exemploWildcards();
            
            // 2. Collections
            System.out.println("\n2️⃣ Collections:");
            collectionsService.exemploListasBasicas();
            
            // 3. Functional
            System.out.println("\n3️⃣ Functional Programming:");
            functionalService.exemploInterfacesFuncionais();
            
            // 4. I/O
            System.out.println("\n4️⃣ I/O Operations:");
            ioService.demonstrarIOOperations();
            
            System.out.println("\n🎉 === DEMONSTRAÇÕES BÁSICAS CONCLUÍDAS ===");
            
            return ResponseEntity.ok("✅ Demonstrações básicas executadas com sucesso! Veja o console e pasta storage/");
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Erro na execução: " + e.getMessage());
        }
    }

    /**
     * Informações sobre o projeto
     */
    @GetMapping("/info")
    public ResponseEntity<String> informacoesProjeto() {
        return ResponseEntity.ok("""
            🎓 === PROJETO EDUCATIVO JAVA SPRING BOOT ===
            
            📖 OBJETIVO:
            Demonstrar conceitos avançados de Java através de paralelos com Laravel/PHP
            
            🛠️ TECNOLOGIAS:
            • Java 17 (LTS)
            • Spring Boot 3.2
            • PostgreSQL 15
            • Docker & Docker Compose
            
            📚 CONCEITOS IMPLEMENTADOS:
            • Generics → Laravel Collections type safety
            • Collections Framework → Laravel Collections
            • Functional Programming → Laravel Higher-order functions
            • Streams API → Laravel Collection methods (map, filter, reduce)
            • Multithreading → Laravel Jobs/Queues
            • I/O Operations → Laravel File Storage
            • SOLID Principles → Laravel Architecture patterns
            
            🚀 ENDPOINTS DISPONÍVEIS:
            • GET /api/demo/info - Estas informações
            • GET /api/demo/generics - Demo Generics
            • GET /api/demo/collections - Demo Collections
            • GET /api/demo/functional - Demo Functional Programming
            • GET /api/demo/streams - Demo Streams
            • GET /api/demo/concurrent - Demo Multithreading
            • GET /api/demo/io - Demo I/O Operations
            • GET /api/demo/basic - Executar demos básicas
            
            💡 COMO USAR:
            1. Execute docker-compose up -d
            2. Acesse http://localhost:8080/api/demo/basic
            3. Veja o console e pasta storage/ para resultados
            
            Happy Coding! �
            """);
    }
}