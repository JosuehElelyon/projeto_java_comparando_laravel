# 🖼️ API de Produtos com ImagePath - Atualização

> **Data:** 10 de outubro de 2025  
> **Objetivo:** Adicionar campo `imagePath` no JSON de retorno da API pública de produtos  
> **Endpoint:** `GET /api/public/products`

---

## 🎯 OBJETIVO DA MUDANÇA

### **Antes:**
API retornava produtos **SEM o caminho da imagem**

```json
{
  "id": 1,
  "name": "Smartphone Samsung Galaxy S23",
  "description": "Smartphone premium com câmera de 50MP",
  "price": 2999.99,
  "quantity": 15,
  "category": "ELETRONICOS"
}
```

### **Depois:**
API agora retorna produtos **COM o caminho da imagem**

```json
{
  "id": 1,
  "name": "Smartphone Samsung Galaxy S23",
  "description": "Smartphone premium com câmera de 50MP",
  "price": 2999.99,
  "quantity": 15,
  "category": "ELETRONICOS",
  "imagePath": "products/1699999999999_smartphone.jpg"
}
```

---

## 📊 ARQUIVOS MODIFICADOS

### **1. ProductPublicDTO.java** (DTO)

**Localização:** `src/main/java/com/portfolio/crud/dto/ProductPublicDTO.java`

#### **Mudança 1: Adicionar campo imagePath no record**

```diff
  public record ProductPublicDTO(
      Long id,
      String name,
      String description,
      Double price,
      Integer quantity,
-     String category
+     String category,
+     String imagePath
  ) {
```

#### **Mudança 2: Adicionar métodos helper**

```java
/**
 * 🖼️ Método customizado: URL completa da imagem
 */
public String imageUrl() {
    if (imagePath == null || imagePath.isEmpty()) {
        return null;
    }
    return "/uploads/" + imagePath;
}

/**
 * 🖼️ Método customizado: Verificar se tem imagem
 */
public boolean hasImage() {
    return imagePath != null && !imagePath.isEmpty();
}
```

---

### **2. PublicApiController.java** (Controller)

**Localização:** `src/main/java/com/portfolio/crud/controller/api/PublicApiController.java`

#### **Mudança: Passar imagePath ao criar DTO**

```diff
  List<ProductPublicDTO> productDTOs = products.stream()
      .map(product -> new ProductPublicDTO(
          product.getId(),
          product.getName(),
          product.getDescription(),
          product.getPrice(),
          product.getQuantity(),
-         product.getCategory()
+         product.getCategory(),
+         product.getImagePath() // 🖼️ Caminho da imagem do produto
      ))
      .collect(Collectors.toList());
```

---

## 🔄 FLUXO DE UPLOAD E RETORNO

### **1️⃣ Upload de Imagem (Formulário de Produto)**

**Endpoint:** `POST /products` ou `POST /products/{id}/edit`

**Processo:**

```
1. Usuário escolhe imagem no formulário
   ↓
2. Formulário envia arquivo via multipart/form-data
   ↓
3. FileUploadService processa o upload:
   - Gera nome único: timestamp_originalname.ext
   - Salva em: uploads/products/
   - Exemplo: uploads/products/1699999999999_smartphone.jpg
   ↓
4. ProductController salva caminho no banco:
   - Campo: image_path
   - Valor: "products/1699999999999_smartphone.jpg"
   ↓
5. Produto salvo com imagePath no banco H2
```

**Código do Upload (FileUploadService):**

```java
public String saveFile(MultipartFile file, String uploadDir) {
    // 1️⃣ Gera nome único
    String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
    
    // 2️⃣ Cria diretório se não existe
    Path uploadPath = Paths.get(uploadDir);
    Files.createDirectories(uploadPath);
    
    // 3️⃣ Salva arquivo
    Path filePath = uploadPath.resolve(fileName);
    file.transferTo(filePath.toFile());
    
    // 4️⃣ Retorna caminho relativo
    return "products/" + fileName;
}
```

---

### **2️⃣ Consulta via API Pública**

**Endpoint:** `GET /api/public/products`

**Processo:**

```
1. Cliente faz requisição GET para /api/public/products
   ↓
2. PublicApiController.getProducts() é chamado
   ↓
3. Busca todos os produtos no banco (ProductRepository.findAll())
   ↓
4. Para cada produto, cria ProductPublicDTO com:
   - id, name, description, price, quantity, category
   - imagePath (do banco: "products/1699999999999_smartphone.jpg")
   ↓
5. Retorna JSON com lista de produtos incluindo imagePath
   ↓
6. Cliente recebe JSON e pode construir URL completa:
   - imagePath: "products/1699999999999_smartphone.jpg"
   - URL completa: "http://localhost:8080/uploads/products/1699999999999_smartphone.jpg"
```

---

## 🌐 COMO USAR NO FRONTEND

### **React / Next.js**

```jsx
// Buscar produtos da API
const fetchProducts = async () => {
  const response = await fetch('http://localhost:8080/api/public/products');
  const products = await response.json();
  return products;
};

// Componente de Produto
function ProductCard({ product }) {
  // Construir URL completa da imagem
  const imageUrl = product.imagePath 
    ? `http://localhost:8080/uploads/${product.imagePath}`
    : '/placeholder.jpg';
  
  return (
    <div className="product-card">
      <img src={imageUrl} alt={product.name} />
      <h3>{product.name}</h3>
      <p>{product.description}</p>
      <span>R$ {product.price.toFixed(2)}</span>
    </div>
  );
}
```

### **Vue.js**

```vue
<template>
  <div class="product-card">
    <img :src="imageUrl" :alt="product.name" />
    <h3>{{ product.name }}</h3>
    <p>{{ product.description }}</p>
    <span>R$ {{ product.price.toFixed(2) }}</span>
  </div>
</template>

<script>
export default {
  props: ['product'],
  computed: {
    imageUrl() {
      return this.product.imagePath
        ? `http://localhost:8080/uploads/${this.product.imagePath}`
        : '/placeholder.jpg';
    }
  }
}
</script>
```

### **Angular**

```typescript
// product.model.ts
export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  quantity: number;
  category: string;
  imagePath: string;
}

// product.component.ts
export class ProductComponent {
  getImageUrl(product: Product): string {
    return product.imagePath
      ? `http://localhost:8080/uploads/${product.imagePath}`
      : '/assets/placeholder.jpg';
  }
}

// product.component.html
<div class="product-card">
  <img [src]="getImageUrl(product)" [alt]="product.name">
  <h3>{{ product.name }}</h3>
  <p>{{ product.description }}</p>
  <span>R$ {{ product.price | number:'1.2-2' }}</span>
</div>
```

---

## 🧪 TESTANDO A API

### **1. Teste Manual (Navegador ou Postman)**

**URL:** `http://localhost:8080/api/public/products`

**Método:** GET

**Resposta Esperada:**

```json
[
  {
    "id": 1,
    "name": "Smartphone Samsung Galaxy S23",
    "description": "Smartphone premium com câmera de 50MP e processador Snapdragon 8 Gen 2",
    "price": 2999.99,
    "quantity": 15,
    "category": "ELETRONICOS",
    "imagePath": "products/1699999999999_smartphone.jpg"
  },
  {
    "id": 2,
    "name": "Notebook Dell Inspiron",
    "description": "Notebook com Intel i5, 8GB RAM e SSD 256GB",
    "price": 3499.99,
    "quantity": 8,
    "category": "INFORMATICA",
    "imagePath": "products/1699999999998_notebook.jpg"
  },
  {
    "id": 3,
    "name": "Mouse Logitech MX Master",
    "description": "Mouse ergonômico sem fio com precisão profissional",
    "price": 349.99,
    "quantity": 25,
    "category": "PERIFERICOS",
    "imagePath": null
  }
]
```

**Observação:** Produtos sem imagem terão `imagePath: null`

---

### **2. Teste com cURL**

```bash
curl -X GET http://localhost:8080/api/public/products
```

---

### **3. Teste com JavaScript (Fetch API)**

```javascript
fetch('http://localhost:8080/api/public/products')
  .then(response => response.json())
  .then(products => {
    console.log('Produtos:', products);
    
    products.forEach(product => {
      console.log(`ID: ${product.id}`);
      console.log(`Nome: ${product.name}`);
      console.log(`Preço: R$ ${product.price}`);
      console.log(`Imagem: ${product.imagePath}`);
      console.log('---');
    });
  });
```

---

### **4. Verificar Imagem no Navegador**

Se o produto tem `imagePath: "products/1699999999999_smartphone.jpg"`:

**URL da imagem:**
```
http://localhost:8080/uploads/products/1699999999999_smartphone.jpg
```

**Teste:**
1. Abra a URL da imagem diretamente no navegador
2. A imagem deve carregar corretamente
3. Se aparecer 404, verifique se o arquivo existe em `uploads/products/`

---

## 🎓 COMPARAÇÃO: LARAVEL vs SPRING BOOT

### **LARAVEL**

#### **1. Model (Product.php)**

```php
class Product extends Model {
    protected $fillable = [
        'name', 'description', 'price', 
        'quantity', 'category', 'image_path'
    ];
    
    // Accessor para URL da imagem
    public function getImageUrlAttribute() {
        return $this->image_path 
            ? asset('storage/' . $this->image_path)
            : null;
    }
}
```

#### **2. Resource (ProductResource.php)**

```php
class ProductResource extends JsonResource {
    public function toArray($request) {
        return [
            'id' => $this->id,
            'name' => $this->name,
            'description' => $this->description,
            'price' => $this->price,
            'quantity' => $this->quantity,
            'category' => $this->category,
            'image_path' => $this->image_path,
            'image_url' => $this->image_url, // Accessor
        ];
    }
}
```

#### **3. Controller (API)**

```php
// routes/api.php
Route::get('/products', function() {
    return ProductResource::collection(Product::all());
});
```

---

### **SPRING BOOT**

#### **1. Model (Product.java)**

```java
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String description;
    private Double price;
    private Integer quantity;
    private String category;
    
    @Column(name = "image_path")
    private String imagePath;
    
    // Getters e Setters...
}
```

#### **2. DTO (ProductPublicDTO.java)**

```java
public record ProductPublicDTO(
    Long id,
    String name,
    String description,
    Double price,
    Integer quantity,
    String category,
    String imagePath
) {
    public String imageUrl() {
        return imagePath != null 
            ? "/uploads/" + imagePath 
            : null;
    }
}
```

#### **3. Controller (API)**

```java
@RestController
@RequestMapping("/api/public")
public class PublicApiController {
    
    @GetMapping("/products")
    public ResponseEntity<List<ProductPublicDTO>> getProducts() {
        List<Product> products = productRepository.findAll();
        
        List<ProductPublicDTO> dtos = products.stream()
            .map(p -> new ProductPublicDTO(
                p.getId(), p.getName(), p.getDescription(),
                p.getPrice(), p.getQuantity(), p.getCategory(),
                p.getImagePath()
            ))
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(dtos);
    }
}
```

---

## 📁 ESTRUTURA DE DIRETÓRIOS

```
java-crud-mvc/
├── uploads/                              # Diretório de uploads (não commitado)
│   └── products/                         # Imagens de produtos
│       ├── 1699999999999_smartphone.jpg
│       ├── 1699999999998_notebook.jpg
│       └── 1699999999997_mouse.jpg
│
├── src/main/
│   ├── java/com/portfolio/crud/
│   │   ├── controller/
│   │   │   ├── ProductController.java    # Controller MVC (upload)
│   │   │   └── api/
│   │   │       └── PublicApiController.java  # API REST (consulta)
│   │   ├── dto/
│   │   │   └── ProductPublicDTO.java     # DTO com imagePath
│   │   ├── model/
│   │   │   └── Product.java              # Model com imagePath
│   │   └── service/
│   │       └── FileUploadService.java    # Serviço de upload
│   │
│   └── resources/
│       ├── application.properties        # Config de upload
│       └── templates/products/
│           └── form.html                 # Formulário de upload
```

---

## 🔒 CONFIGURAÇÃO DE SEGURANÇA

### **SecurityConfig.java**

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
            // ✅ Permitir acesso público aos uploads
            .requestMatchers("/uploads/**").permitAll()
            
            // ✅ Permitir acesso público à API
            .requestMatchers("/api/public/**").permitAll()
            
            // 🔒 Outras rotas exigem autenticação
            .anyRequest().authenticated()
        );
        
        return http.build();
    }
}
```

**Observação:** Os uploads são **públicos** para que a API possa servir as imagens.

---

## 📊 DADOS NO BANCO H2

### **Tabela products**

| id | name | description | price | quantity | category | image_path |
|----|------|-------------|-------|----------|----------|------------|
| 1 | Smartphone Samsung | Smartphone premium... | 2999.99 | 15 | ELETRONICOS | products/1699999999999_smartphone.jpg |
| 2 | Notebook Dell | Notebook com Intel... | 3499.99 | 8 | INFORMATICA | products/1699999999998_notebook.jpg |
| 3 | Mouse Logitech | Mouse ergonômico... | 349.99 | 25 | PERIFERICOS | null |

**SQL:**

```sql
SELECT id, name, price, image_path 
FROM products;
```

**Resultado:**

```
id | name                    | price   | image_path
---+-------------------------+---------+-------------------------------------
 1 | Smartphone Samsung...   | 2999.99 | products/1699999999999_smartphone.jpg
 2 | Notebook Dell...        | 3499.99 | products/1699999999998_notebook.jpg
 3 | Mouse Logitech...       | 349.99  | null
```

---

## ✅ CHECKLIST DE IMPLEMENTAÇÃO

- [x] ✅ Campo `imagePath` adicionado ao `ProductPublicDTO`
- [x] ✅ `PublicApiController` atualizado para passar `imagePath`
- [x] ✅ Métodos helper `imageUrl()` e `hasImage()` criados
- [x] ✅ Documentação atualizada nos comentários
- [x] ✅ Exemplo de resposta JSON atualizado
- [x] ✅ Comparação Laravel vs Spring Boot documentada
- [x] ✅ Exemplos de uso no frontend (React, Vue, Angular)
- [x] ✅ Guia de testes criado

---

## 🎯 RESULTADO FINAL

### **API Endpoint:**
```
GET http://localhost:8080/api/public/products
```

### **JSON de Resposta:**

```json
[
  {
    "id": 1,
    "name": "Smartphone Samsung Galaxy S23",
    "description": "Smartphone premium com câmera de 50MP",
    "price": 2999.99,
    "quantity": 15,
    "category": "ELETRONICOS",
    "imagePath": "products/1699999999999_smartphone.jpg"
  }
]
```

### **URL da Imagem:**

```
http://localhost:8080/uploads/products/1699999999999_smartphone.jpg
```

### **Uso no Frontend:**

```javascript
const imageUrl = `http://localhost:8080/uploads/${product.imagePath}`;
```

---

**🎉 IMPLEMENTAÇÃO COMPLETA!**

Agora a API de produtos retorna o caminho da imagem, permitindo que frontends externos (React, Vue, Angular, etc.) exibam as imagens dos produtos!

**🧪 Teste agora:** `http://localhost:8080/api/public/products`
