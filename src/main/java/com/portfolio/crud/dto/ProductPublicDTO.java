package com.portfolio.crud.dto;

/**
 * 📦 DTO - Data Transfer Object para Produto Público
 * 
 * 🎯 OBJETIVO: Formatar dados de produtos para API pública
 * 
 * ════════════════════════════════════════════════════════════════
 * ✅ RESPOSTA JSON:
 * ════════════════════════════════════════════════════════════════
 * {
 *   "id": 1,
 *   "name": "Smartphone Samsung Galaxy S23",
 *   "description": "Smartphone premium com câmera de 50MP...",
 *   "price": 2999.99,
 *   "quantity": 15,
 *   "category": "ELETRONICOS",
 *   "imagePath": "products/1699999999999_smartphone.jpg"
 * }
 * ════════════════════════════════════════════════════════════════
 * 
 * 💡 COMPARAÇÃO COM LARAVEL:
 * 
 * ════════════════════════════════════════════════════════════════
 * LARAVEL (ProductResource.php):
 * ════════════════════════════════════════════════════════════════
 * class ProductResource extends JsonResource {
 *     public function toArray($request) {
 *         return [
 *             'id' => $this->id,
 *             'name' => $this->name,
 *             'description' => $this->description,
 *             'price' => $this->price,
 *             'quantity' => $this->quantity,
 *             'category' => $this->category,
 *             'image_path' => $this->image_path,
 *         ];
 *     }
 * }
 * 
 * // Uso no Controller:
 * return ProductResource::collection(Product::all());
 * ════════════════════════════════════════════════════════════════
 * 
 * ════════════════════════════════════════════════════════════════
 * SPRING BOOT (ProductPublicDTO.java - Este arquivo):
 * ════════════════════════════════════════════════════════════════
 * public record ProductPublicDTO(
 *     Long id,
 *     String name,
 *     String description,
 *     BigDecimal price,
 *     Integer quantity,
 *     String category,
 *     String imagePath
 * ) {}
 * 
 * // Uso no Controller:
 * List<ProductPublicDTO> dtos = products.stream()
 *     .map(p -> new ProductPublicDTO(
 *         p.getId(), p.getName(), p.getDescription(),
 *         p.getPrice(), p.getQuantity(), p.getCategory(),
 *         p.getImagePath()
 *     ))
 *     .collect(Collectors.toList());
 * ════════════════════════════════════════════════════════════════
 * 
 * 🔑 VANTAGENS DO DTO:
 * 
 * 1️⃣ Segurança: Controla exatamente o que é exposto
 * 2️⃣ Flexibilidade: Pode formatar dados (ex: preço formatado)
 * 3️⃣ Documentação: Estrutura clara da resposta da API
 * 4️⃣ Desacoplamento: Mudanças no model não afetam a API
 */
public record ProductPublicDTO(
    Long id,
    String name,
    String description,
    Double price,
    Integer quantity,
    String category,
    String imagePath
) {
    /**
     * 📚 COMO USAR:
     * 
     * // Criar DTO a partir de Product
     * Product product = productRepository.findById(1L).get();
     * ProductPublicDTO dto = new ProductPublicDTO(
     *     product.getId(),
     *     product.getName(),
     *     product.getDescription(),
     *     product.getPrice(),
     *     product.getQuantity(),
     *     product.getCategory(),
     *     product.getImagePath()
     * );
     * 
     * // Acessar dados
     * System.out.println(dto.name());      // "Smartphone Samsung"
     * System.out.println(dto.price());     // 2999.99
     * System.out.println(dto.quantity());  // 15
     * System.out.println(dto.imagePath()); // "products/1699999999999_smartphone.jpg"
     */
    
    /**
     * 🎨 Método customizado: Preço formatado
     * 
     * Exemplo:
     * dto.formattedPrice() -> "R$ 2.999,99"
     */
    public String formattedPrice() {
        return String.format("R$ %.2f", price);
    }
    
    /**
     * 📊 Método customizado: Verificar se está em estoque
     * 
     * Exemplo:
     * dto.inStock() -> true (se quantity > 0)
     */
    public boolean inStock() {
        return quantity != null && quantity > 0;
    }
    
    /**
     * 🖼️ Método customizado: URL completa da imagem
     * 
     * Exemplo:
     * dto.imageUrl() -> "http://localhost:8080/uploads/products/1699999999999_smartphone.jpg"
     * 
     * 💡 Use isso no frontend para exibir a imagem:
     * <img src={product.imageUrl()} alt={product.name()} />
     */
    public String imageUrl() {
        if (imagePath == null || imagePath.isEmpty()) {
            return null;
        }
        return "/uploads/" + imagePath;
    }
    
    /**
     * 🖼️ Método customizado: Verificar se tem imagem
     * 
     * Exemplo:
     * dto.hasImage() -> true (se imagePath não é null)
     */
    public boolean hasImage() {
        return imagePath != null && !imagePath.isEmpty();
    }
}
