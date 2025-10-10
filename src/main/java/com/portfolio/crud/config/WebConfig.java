package com.portfolio.crud.config;

import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 📁 WebConfig - Configuração para servir arquivos estáticos (uploads)
 * 
 * ═══════════════════════════════════════════════════════════════════
 * 🎓 COMPARAÇÃO LARAVEL VS SPRING BOOT - SERVIR ARQUIVOS
 * ═══════════════════════════════════════════════════════════════════
 * 
 * LARAVEL (PHP):
 * --------------
 * 1. Criar link simbólico:
 *    php artisan storage:link
 *    
 *    Isso cria:
 *    public/storage -> storage/app/public
 * 
 * 2. Acessar arquivo:
 *    http://localhost/storage/products/file.jpg
 *    
 *    Blade:
 *    <img src="{{ Storage::url($product->image) }}">
 *    <img src="{{ asset('storage/products/file.jpg') }}">
 * 
 * 3. Configuração automática:
 *    - Laravel já serve arquivos em public/
 *    - Não precisa configuração extra
 * 
 * 
 * SPRING BOOT (JAVA):
 * -------------------
 * 1. Configurar ResourceHandler:
 *    registry.addResourceHandler("/uploads/**")
 *            .addResourceLocations("file:uploads/");
 * 
 * 2. Acessar arquivo:
 *    http://localhost:8080/uploads/products/file.jpg
 *    
 *    Thymeleaf:
 *    <img th:src="@{/uploads/products/__${product.imagePath}__}">
 *    <img th:src="@{'/uploads/' + ${product.imagePath}}">
 * 
 * 3. Configuração manual:
 *    - Precisa implementar WebMvcConfigurer
 *    - Mapear path virtual para path físico
 * 
 * ═══════════════════════════════════════════════════════════════════
 * 
 * 💡 O QUE ESTA CLASSE FAZ:
 * 
 * Mapeia URLs como:
 * http://localhost:8080/uploads/products/file.jpg
 *                       ↓↓↓↓↓↓↓↓
 * Para arquivos físicos em:
 * uploads/products/file.jpg (no disco)
 * 
 * ═══════════════════════════════════════════════════════════════════
 * 
 * 📝 EXEMPLO DE USO:
 * 
 * 1. Salvar arquivo:
 *    String path = fileUploadService.saveFile(file, "products");
 *    // Retorna: "products/uuid-file.jpg"
 * 
 * 2. Salvar no banco:
 *    product.setImagePath(path);
 *    productRepository.save(product);
 * 
 * 3. Exibir no Thymeleaf:
 *    <img th:src="@{'/uploads/' + ${product.imagePath}}">
 *    // Gera: <img src="/uploads/products/uuid-file.jpg">
 * 
 * 4. Navegador acessa:
 *    http://localhost:8080/uploads/products/uuid-file.jpg
 *    // Esta classe serve o arquivo físico
 * 
 * ═══════════════════════════════════════════════════════════════════
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    // 📁 Diretório de uploads (deve ser o mesmo do FileUploadService)
    @Value("${file.upload-dir:uploads}")
    private String uploadDir;
    
    /**
     * 🌐 Configurar handler para servir arquivos de upload
     * 
     * Laravel equivalente:
     * php artisan storage:link
     * (cria link simbólico public/storage -> storage/app/public)
     * 
     * Spring Boot:
     * Mapeia /uploads/** para uploads/ (diretório físico)
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Converter path relativo para path absoluto
        // CORREÇÃO: Adicionar barra no final para evitar problemas
        String uploadPath = Paths.get(uploadDir).toAbsolutePath().toUri().toString();
        if (!uploadPath.endsWith("/")) {
            uploadPath += "/";
        }
        
        // Mapear /uploads/** para diretório físico
        registry
            .addResourceHandler("/uploads/**")  // URL virtual
            .addResourceLocations(uploadPath);  // Diretório físico
        
        System.out.println("📁 Uploads configurados:");
        System.out.println("   URL: /uploads/**");
        System.out.println("   Path: " + uploadPath);
        System.out.println("   Path absoluto: " + Paths.get(uploadDir).toAbsolutePath());
        
        // Também configurar /images/** para recursos estáticos
        registry
            .addResourceHandler("/images/**")
            .addResourceLocations("classpath:/static/images/");
    }
}
