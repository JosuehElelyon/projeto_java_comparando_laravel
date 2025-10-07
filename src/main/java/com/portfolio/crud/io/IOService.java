package com.portfolio.crud.io;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.crud.model.Product;

/**
 * Demonstração de I/O (Input/Output) em Java
 * Paralelo Laravel: File Storage, CSV Import/Export, HTTP Client, Logging
 * 
 * Laravel equivalentes:
 * - Storage::disk() -> Files.write(), Paths.get()
 * - Http::get() -> HttpURLConnection, HttpClient
 * - Log::info() -> java.util.logging, SLF4J
 * - CSV import/export -> Manual CSV parsing (sem dependência externa)
 */
@Service
public class IOService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    // =====================================================
    // 1. FILE I/O - Manipulação de Arquivos
    // =====================================================

    /**
     * Escrita de arquivos - Similar ao Storage::put() do Laravel
     */
    public void writeTextFile(String filename, String content) {
        try {
            Path path = Paths.get("storage", filename);
            
            // Cria diretório se não existir (mkdir -p)
            Files.createDirectories(path.getParent());
            
            // Escreve arquivo
            Files.writeString(path, content, StandardCharsets.UTF_8);
            
            System.out.println("✅ Arquivo salvo: " + path.toAbsolutePath());
            
        } catch (IOException e) {
            System.err.println("❌ Erro ao escrever arquivo: " + e.getMessage());
        }
    }

    /**
     * Leitura de arquivos - Similar ao Storage::get() do Laravel
     */
    public String readTextFile(String filename) {
        try {
            Path path = Paths.get("storage", filename);
            
            if (!Files.exists(path)) {
                throw new FileNotFoundException("Arquivo não encontrado: " + filename);
            }
            
            String content = Files.readString(path, StandardCharsets.UTF_8);
            System.out.println("✅ Arquivo lido: " + filename + " (" + content.length() + " chars)");
            
            return content;
            
        } catch (IOException e) {
            System.err.println("❌ Erro ao ler arquivo: " + e.getMessage());
            return null;
        }
    }

    /**
     * Listagem de arquivos - Similar ao Storage::files() do Laravel
     */
    public List<String> listFiles(String directory) {
        try {
            Path dirPath = Paths.get("storage", directory);
            
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
                return new ArrayList<>();
            }
            
            try (Stream<Path> paths = Files.walk(dirPath, 1)) {
                return paths
                    .filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .collect(Collectors.toList());
            }
            
        } catch (IOException e) {
            System.err.println("❌ Erro ao listar arquivos: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // =====================================================
    // 2. JSON I/O - Similar ao Laravel Collections/JSON
    // =====================================================

    /**
     * Salvar objetos como JSON - Similar ao response()->json() Laravel
     */
    public void saveProductsAsJson(List<Product> products, String filename) {
        try {
            Path path = Paths.get("storage", "json", filename);
            Files.createDirectories(path.getParent());
            
            // Converte para JSON
            String json = objectMapper.writerWithDefaultPrettyPrinter()
                                    .writeValueAsString(products);
            
            Files.writeString(path, json, StandardCharsets.UTF_8);
            
            System.out.println("✅ Produtos salvos em JSON: " + path.toAbsolutePath());
            System.out.println("📄 Preview: " + json.substring(0, Math.min(100, json.length())) + "...");
            
        } catch (IOException e) {
            System.err.println("❌ Erro ao salvar JSON: " + e.getMessage());
        }
    }

    /**
     * Carregar objetos do JSON - Similar ao collect()->fromJson() Laravel
     */
    public List<Product> loadProductsFromJson(String filename) {
        try {
            Path path = Paths.get("storage", "json", filename);
            
            if (!Files.exists(path)) {
                System.out.println("⚠️ Arquivo JSON não encontrado, retornando lista vazia");
                return new ArrayList<>();
            }
            
            String json = Files.readString(path, StandardCharsets.UTF_8);
            
            // Converte JSON para objetos
            Product[] productArray = objectMapper.readValue(json, Product[].class);
            List<Product> products = Arrays.asList(productArray);
            
            System.out.println("✅ Carregados " + products.size() + " produtos do JSON");
            
            return products;
            
        } catch (IOException e) {
            System.err.println("❌ Erro ao carregar JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // =====================================================
    // 3. CSV I/O - Similar ao Laravel Excel/CSV
    // =====================================================

    /**
     * Export CSV - Similar ao Excel::download() do Laravel
     */
    public void exportProductsToCsv(List<Product> products, String filename) {
        try {
            Path path = Paths.get("storage", "csv", filename);
            Files.createDirectories(path.getParent());
            
            try (PrintWriter writer = new PrintWriter(
                    Files.newBufferedWriter(path, StandardCharsets.UTF_8))) {
                
                // Header CSV
                writer.println("id,name,description,price");
                
                // Dados dos produtos
                for (Product product : products) {
                    writer.printf("%s,\"%s\",\"%s\",%.2f%n",
                        product.getId() != null ? product.getId() : "",
                        escapeCSV(product.getName()),
                        escapeCSV(product.getDescription()),
                        product.getPrice() != null ? product.getPrice() : 0.0
                    );
                }
            }
            
            System.out.println("✅ CSV exportado: " + path.toAbsolutePath());
            System.out.println("📊 Total de registros: " + products.size());
            
        } catch (IOException e) {
            System.err.println("❌ Erro ao exportar CSV: " + e.getMessage());
        }
    }

    /**
     * Import CSV - Similar ao Excel::import() do Laravel
     */
    public List<Product> importProductsFromCsv(String filename) {
        try {
            Path path = Paths.get("storage", "csv", filename);
            
            if (!Files.exists(path)) {
                System.out.println("⚠️ Arquivo CSV não encontrado");
                return new ArrayList<>();
            }
            
            List<Product> products = new ArrayList<>();
            
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String line;
                boolean isHeader = true;
                
                while ((line = reader.readLine()) != null) {
                    if (isHeader) {
                        isHeader = false;
                        continue; // Pula o header
                    }
                    
                    String[] values = parseCSVLine(line);
                    if (values.length >= 4) {
                        Product product = new Product();
                        
                        // Parse dos campos
                        if (!values[0].trim().isEmpty()) {
                            try {
                                product.setId(Long.parseLong(values[0].trim()));
                            } catch (NumberFormatException ignored) {}
                        }
                        
                        product.setName(values[1].replace("\"", "").trim());
                        product.setDescription(values[2].replace("\"", "").trim());
                        
                        try {
                            product.setPrice(Double.parseDouble(values[3].trim()));
                        } catch (NumberFormatException e) {
                            product.setPrice(0.0);
                        }
                        
                        products.add(product);
                    }
                }
            }
            
            System.out.println("✅ CSV importado: " + products.size() + " produtos");
            return products;
            
        } catch (IOException e) {
            System.err.println("❌ Erro ao importar CSV: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Método auxiliar para escapar valores CSV
     */
    private String escapeCSV(String value) {
        if (value == null) return "";
        // Escapa aspas duplas e quebras de linha
        return value.replace("\"", "\"\"");
    }
    
    /**
     * Parser simples para linha CSV
     */
    private String[] parseCSVLine(String line) {
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder currentField = new StringBuilder();
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(currentField.toString());
                currentField = new StringBuilder();
            } else {
                currentField.append(c);
            }
        }
        
        result.add(currentField.toString());
        return result.toArray(new String[0]);
    }

    // =====================================================
    // 4. HTTP I/O - Similar ao Http Client do Laravel
    // =====================================================

    /**
     * HTTP GET Request - Similar ao Http::get() do Laravel
     */
    public String httpGet(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            
            // Configuração da requisição
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", "Java-HTTP-Client");
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(10000);
            
            int responseCode = connection.getResponseCode();
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Lê resposta
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    
                    StringBuilder response = new StringBuilder();
                    String line;
                    
                    while ((line = reader.readLine()) != null) {
                        response.append(line).append('\n');
                    }
                    
                    System.out.println("✅ HTTP GET successful: " + responseCode);
                    return response.toString();
                }
                
            } else {
                System.err.println("❌ HTTP Error: " + responseCode);
                return null;
            }
            
        } catch (IOException e) {
            System.err.println("❌ Erro na requisição HTTP: " + e.getMessage());
            return null;
        }
    }

    /**
     * HTTP POST Request - Similar ao Http::post() do Laravel
     */
    public String httpPost(String urlString, String jsonBody) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            
            // Configuração POST
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setDoOutput(true);
            
            // Envia body
            try (OutputStreamWriter writer = new OutputStreamWriter(
                    connection.getOutputStream(), StandardCharsets.UTF_8)) {
                writer.write(jsonBody);
                writer.flush();
            }
            
            int responseCode = connection.getResponseCode();
            
            // Lê resposta
            InputStream inputStream = (responseCode >= 200 && responseCode < 300) 
                ? connection.getInputStream() 
                : connection.getErrorStream();
            
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                
                StringBuilder response = new StringBuilder();
                String line;
                
                while ((line = reader.readLine()) != null) {
                    response.append(line).append('\n');
                }
                
                System.out.println("✅ HTTP POST: " + responseCode);
                return response.toString();
            }
            
        } catch (IOException e) {
            System.err.println("❌ Erro no POST HTTP: " + e.getMessage());
            return null;
        }
    }

    // =====================================================
    // 5. LOGGING I/O - Similar ao Log do Laravel
    // =====================================================

    /**
     * Sistema de Log customizado - Similar ao Log::info() Laravel
     */
    public void logToFile(String level, String message) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            String logEntry = String.format("[%s] %s: %s%n", timestamp, level.toUpperCase(), message);
            
            Path logPath = Paths.get("storage", "logs", "application.log");
            Files.createDirectories(logPath.getParent());
            
            // Append ao arquivo de log
            Files.writeString(logPath, logEntry, StandardCharsets.UTF_8, 
                            StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            
            System.out.println("📝 Log registrado: " + level + " - " + message);
            
        } catch (IOException e) {
            System.err.println("❌ Erro ao escrever log: " + e.getMessage());
        }
    }

    public void logInfo(String message) {
        logToFile("INFO", message);
    }

    public void logError(String message) {
        logToFile("ERROR", message);
    }

    public void logWarning(String message) {
        logToFile("WARNING", message);
    }

    // =====================================================
    // 6. ASYNC I/O - Similar às Jobs/Queues do Laravel
    // =====================================================

    /**
     * Processamento assíncrono de arquivos - Similar às Jobs do Laravel
     */
    public CompletableFuture<Void> processFileAsync(String filename, List<Product> products) {
        return CompletableFuture.runAsync(() -> {
            try {
                logInfo("Iniciando processamento assíncrono de: " + filename);
                
                // Simula processamento pesado
                Thread.sleep(2000);
                
                // Salva JSON
                saveProductsAsJson(products, filename + ".json");
                
                // Salva CSV  
                exportProductsToCsv(products, filename + ".csv");
                
                logInfo("Processamento concluído: " + filename);
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logError("Processamento interrompido: " + e.getMessage());
            } catch (Exception e) {
                logError("Erro no processamento: " + e.getMessage());
            }
        });
    }

    // =====================================================
    // 7. MÉTODOS UTILITÁRIOS PARA DEMONSTRAÇÃO
    // =====================================================

    /**
     * Demonstração completa de I/O operations
     */
    public void demonstrarIOOperations() {
        System.out.println("\n🔄 === DEMONSTRAÇÃO I/O OPERATIONS ===");
        
        // 1. Criar produtos de exemplo
        List<Product> products = Arrays.asList(
            createSampleProduct("Notebook Dell", "Notebook para desenvolvimento", 2500.00),
            createSampleProduct("Mouse Logitech", "Mouse ergonômico", 150.00),
            createSampleProduct("Teclado Mecânico", "Teclado para programadores", 300.00)
        );
        
        // 2. File I/O
        System.out.println("\n📁 File I/O:");
        writeTextFile("exemplo.txt", "Conteúdo de exemplo para demonstração");
        String content = readTextFile("exemplo.txt");
        System.out.println("Conteúdo lido: " + content);
        
        // 3. JSON I/O
        System.out.println("\n🔗 JSON I/O:");
        saveProductsAsJson(products, "produtos.json");
        List<Product> loadedProducts = loadProductsFromJson("produtos.json");
        System.out.println("Produtos carregados: " + loadedProducts.size());
        
        // 4. CSV I/O
        System.out.println("\n📊 CSV I/O:");
        exportProductsToCsv(products, "produtos.csv");
        
        // 5. Logging
        System.out.println("\n📝 Logging:");
        logInfo("Sistema iniciado com sucesso");
        logWarning("Esta é uma mensagem de aviso");
        logError("Simulação de erro para demonstração");
        
        // 6. Async Processing
        System.out.println("\n⚡ Async I/O:");
        CompletableFuture<Void> asyncTask = processFileAsync("produtos_async", products);
        
        try {
            asyncTask.get(); // Aguarda conclusão para demonstração
        } catch (Exception e) {
            logError("Erro no processamento assíncrono: " + e.getMessage());
        }
        
        // 7. Listagem de arquivos
        System.out.println("\n📂 Arquivos criados:");
        listFiles("json").forEach(file -> System.out.println("JSON: " + file));
        listFiles("csv").forEach(file -> System.out.println("CSV: " + file));
        listFiles("logs").forEach(file -> System.out.println("LOG: " + file));
        
        System.out.println("\n✅ Demonstração I/O concluída!");
    }

    private Product createSampleProduct(String name, String description, double price) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        return product;
    }
}