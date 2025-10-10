package com.portfolio.crud.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 📸 FileUploadService - Serviço para Upload de Arquivos
 * 
 * ═══════════════════════════════════════════════════════════════════
 * 🎓 COMPARAÇÃO LARAVEL VS SPRING BOOT - UPLOAD DE ARQUIVOS
 * ═══════════════════════════════════════════════════════════════════
 * 
 * LARAVEL (PHP):
 * --------------
 * 1. Configuração em config/filesystems.php:
 *    'disks' => [
 *        'public' => [
 *            'driver' => 'local',
 *            'root' => storage_path('app/public'),
 *        ]
 *    ]
 * 
 * 2. Upload de arquivo:
 *    $path = $request->file('image')->store('products', 'public');
 * 
 * 3. Criar link simbólico:
 *    php artisan storage:link
 * 
 * 4. Recuperar arquivo:
 *    Storage::url($path) // Retorna: /storage/products/filename.jpg
 * 
 * 5. Deletar arquivo:
 *    Storage::disk('public')->delete($path);
 * 
 * 
 * SPRING BOOT (JAVA):
 * -------------------
 * 1. Configuração em application.properties:
 *    file.upload-dir=uploads/products
 *    spring.servlet.multipart.max-file-size=5MB
 * 
 * 2. Upload de arquivo:
 *    fileUploadService.saveFile(file, "products");
 * 
 * 3. Arquivos salvos em:
 *    uploads/products/uuid-filename.jpg
 * 
 * 4. Recuperar arquivo:
 *    <img src="/uploads/products/filename.jpg">
 * 
 * 5. Deletar arquivo:
 *    fileUploadService.deleteFile(filename);
 * 
 * ═══════════════════════════════════════════════════════════════════
 * 
 * 💡 PRINCIPAIS DIFERENÇAS:
 * 
 * Laravel:
 * - Usa facade Storage:: (mais simples)
 * - Link simbólico para /storage
 * - Configuração em config/filesystems.php
 * - Retorna path relativo automaticamente
 * 
 * Spring Boot:
 * - Usa java.nio.file (mais verboso)
 * - Servir arquivos via @Configuration
 * - Configuração em application.properties
 * - Gerencia path manualmente
 * 
 * ═══════════════════════════════════════════════════════════════════
 * 
 * 🔧 COMO FUNCIONA ESTE SERVICE:
 * 
 * 1. saveFile(file, folder):
 *    - Valida se arquivo é imagem
 *    - Gera nome único (UUID + nome original)
 *    - Cria pasta se não existir
 *    - Salva arquivo
 *    - Retorna caminho relativo
 * 
 * 2. deleteFile(filename):
 *    - Deleta arquivo físico do disco
 * 
 * 3. getFileExtension(filename):
 *    - Extrai extensão do arquivo (.jpg, .png)
 * 
 * 4. isImageFile(file):
 *    - Valida se é imagem válida
 * 
 * ═══════════════════════════════════════════════════════════════════
 */
@Service
public class FileUploadService {
    
    // 📁 Diretório base para uploads
    // Laravel: storage_path('app/public')
    // Spring Boot: uploads/ (configurável)
    @Value("${file.upload-dir:uploads}")
    private String uploadDir;
    
    /**
     * 💾 Salvar arquivo no servidor
     * 
     * Laravel equivalente:
     * $path = $request->file('image')->store('products', 'public');
     * 
     * @param file MultipartFile do formulário
     * @param subfolder Subpasta (ex: "products", "users")
     * @return String caminho relativo do arquivo salvo
     * @throws IOException se houver erro ao salvar
     */
    public String saveFile(MultipartFile file, String subfolder) throws IOException {
        // 1️⃣ Validar se arquivo não está vazio
        if (file.isEmpty()) {
            throw new IOException("❌ Arquivo está vazio!");
        }
        
        // 2️⃣ Validar se é uma imagem
        if (!isImageFile(file)) {
            throw new IOException("❌ Apenas arquivos de imagem são permitidos (JPG, PNG, GIF)");
        }
        
        // 3️⃣ Gerar nome único para evitar conflitos
        // Laravel: Hash::make() ou uniqid()
        // Spring Boot: UUID.randomUUID()
        String originalFilename = file.getOriginalFilename();
        String uniqueFilename = UUID.randomUUID().toString() + "-" + originalFilename;
        
        // 4️⃣ Criar path completo
        // Laravel: storage_path('app/public/products/file.jpg')
        // Spring Boot: uploads/products/file.jpg
        Path uploadPath = Paths.get(uploadDir, subfolder);
        
        // 5️⃣ Criar diretório se não existir
        // Laravel: Storage::makeDirectory() (automático)
        // Spring Boot: Files.createDirectories()
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
            System.out.println("📁 Diretório criado: " + uploadPath);
        }
        
        // 6️⃣ Salvar arquivo
        Path filePath = uploadPath.resolve(uniqueFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        // 7️⃣ Retornar caminho relativo (para salvar no banco)
        // Laravel: 'products/uuid-filename.jpg'
        // Spring Boot: 'products/uuid-filename.jpg'
        String relativePath = subfolder + "/" + uniqueFilename;
        
        System.out.println("✅ Arquivo salvo: " + relativePath);
        return relativePath;
    }
    
    /**
     * 🗑️ Deletar arquivo do servidor
     * 
     * Laravel equivalente:
     * Storage::disk('public')->delete($path);
     * 
     * @param relativePath Caminho relativo (ex: "products/file.jpg")
     * @return boolean true se deletado com sucesso
     */
    public boolean deleteFile(String relativePath) {
        try {
            if (relativePath == null || relativePath.isEmpty()) {
                return false;
            }
            
            // Construir path completo
            Path filePath = Paths.get(uploadDir, relativePath);
            
            // Deletar arquivo se existir
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                System.out.println("🗑️ Arquivo deletado: " + relativePath);
                return true;
            }
            
            return false;
        } catch (IOException e) {
            System.err.println("❌ Erro ao deletar arquivo: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 🔍 Extrair extensão do arquivo
     * 
     * @param filename Nome do arquivo
     * @return String extensão (.jpg, .png, etc)
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        
        return filename.substring(lastDotIndex);
    }
    
    /**
     * ✅ Validar se arquivo é uma imagem
     * 
     * Laravel equivalente:
     * $request->validate([
     *     'image' => 'required|image|mimes:jpeg,png,jpg,gif|max:2048'
     * ]);
     * 
     * @param file Arquivo para validar
     * @return boolean true se for imagem válida
     */
    private boolean isImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null) {
            return false;
        }
        
        // Tipos MIME válidos para imagens
        return contentType.equals("image/jpeg") ||
               contentType.equals("image/png") ||
               contentType.equals("image/gif") ||
               contentType.equals("image/jpg") ||
               contentType.equals("image/webp");
    }
    
    /**
     * 📏 Validar tamanho do arquivo
     * 
     * @param file Arquivo para validar
     * @param maxSizeInMB Tamanho máximo em MB
     * @return boolean true se dentro do limite
     */
    public boolean isFileSizeValid(MultipartFile file, long maxSizeInMB) {
        long maxSizeInBytes = maxSizeInMB * 1024 * 1024; // Converter MB para bytes
        return file.getSize() <= maxSizeInBytes;
    }
    
    /**
     * 🌐 Obter URL público do arquivo
     * 
     * Laravel equivalente:
     * Storage::url($path) // Retorna: /storage/products/file.jpg
     * 
     * @param relativePath Caminho relativo
     * @return String URL pública
     */
    public String getFileUrl(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return "/images/no-image.png"; // Imagem padrão
        }
        return "/" + uploadDir + "/" + relativePath;
    }
}
