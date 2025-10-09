# 🎓 **GUIA COMPLETO: GraphQL vs REST API**

## 📋 **Índice**
1. [O que são APIs?](#o-que-são-apis)
2. [REST vs GraphQL - Diferenças](#rest-vs-graphql)
3. [APIs REST Criadas](#apis-rest-criadas)
4. [GraphQL Implementado](#graphql-implementado)
5. [Como Testar](#como-testar)
6. [Integração com API Externa](#integração-com-api-externa)
7. [Comparação Laravel vs Spring Boot](#comparação-laravel)

---

## 🌐 **1. O que são APIs?**

### **Analogia do Restaurante** 🍕

Imagine que você está em um restaurante:

| Elemento | Representação |
|---|---|
| **Você** | Aplicação Frontend (celular, site) |
| **Garçom** | API (intermediário) |
| **Cozinha** | Banco de Dados |
| **Cardápio** | Documentação da API |

O **garçom (API)** leva seu pedido para a cozinha e traz a comida de volta!

---

## ⚔️ **2. REST vs GraphQL - A Diferença Principal**

### **🍕 REST API (Tradicional)**
```
Você pede: "Quero uma pizza"
Recebe: Pizza COMPLETA (massa, queijo, molho, borda, caixa, guardanapo, talher)

✅ Vantagem: Simples de entender
❌ Problema: Recebe TUDO, mesmo que não precise (Over-fetching)
```

### **🧀 GraphQL (Moderno)**
```
Você pede: "Quero APENAS queijo"
Recebe: SOMENTE queijo

✅ Vantagem: Recebe EXATAMENTE o que pediu
❌ Problema: Mais complexo de configurar
```

---

## 📊 **Tabela Comparativa Detalhada**

| Característica | REST API | GraphQL |
|---|---|---|
| **Endpoints** | Múltiplos (`/users`, `/products`) | Um único (`/graphql`) |
| **Dados retornados** | Tudo (pode ter dados extras) | Só o que você solicitar |
| **Requisições múltiplas** | Precisa fazer várias chamadas | Uma única chamada busca tudo |
| **Documentação** | Swagger, OpenAPI | Schema introspectivo (auto-documentado) |
| **Cache** | Fácil (HTTP cache padrão) | Mais complexo |
| **Aprendizado** | ✅ Mais fácil | ⚠️ Curva de aprendizado maior |
| **Laravel** | `Route::apiResource()` | Pacote `rebing/graphql-laravel` |
| **Spring Boot** | `@RestController` | `spring-boot-starter-graphql` |

---

## 🛠️ **3. APIs REST Criadas no Projeto**

### **📍 API 1: Listar Usuários**

**Endpoint:** `GET /api/public/users`

**Descrição:** Retorna lista de todos os usuários (nome e email apenas)

**Exemplo de Resposta:**
```json
[
  {
    "id": 1,
    "name": "João Silva",
    "email": "joao@example.com"
  },
  {
    "id": 2,
    "name": "Maria Santos",
    "email": "maria@example.com"
  },
  {
    "id": 3,
    "name": "Admin User",
    "email": "admin@example.com"
  }
]
```

**🔒 Segurança:** NÃO retorna senha, tokens ou dados sensíveis (uso de DTO)

**💡 Comparação Laravel:**
```php
// Laravel (routes/api.php)
Route::get('/users', function() {
    return UserResource::collection(User::all());
});
```

**🎯 Spring Boot (PublicApiController.java):**
```java
@GetMapping("/users")
public ResponseEntity<List<UserPublicDTO>> getUsers() {
    return ResponseEntity.ok(userDTOs);
}
```

---

### **📍 API 2: Listar Produtos**

**Endpoint:** `GET /api/public/products`

**Descrição:** Retorna lista completa de produtos com todas as informações

**Exemplo de Resposta:**
```json
[
  {
    "id": 1,
    "name": "Smartphone Samsung Galaxy S23",
    "description": "Smartphone premium com câmera de 50MP",
    "price": 2999.99,
    "quantity": 15,
    "category": "ELETRONICOS"
  },
  {
    "id": 2,
    "name": "Notebook Dell Inspiron",
    "description": "Notebook com Intel i5 e 8GB RAM",
    "price": 3499.99,
    "quantity": 8,
    "category": "INFORMATICA"
  }
]
```

**💡 Comparação Laravel:**
```php
// Laravel
Route::get('/products', function() {
    return ProductResource::collection(Product::all());
});
```

---

### **📍 API 3: Estatísticas**

**Endpoint:** `GET /api/public/stats`

**Descrição:** Retorna estatísticas gerais do sistema

**Exemplo de Resposta:**
```json
{
  "totalUsers": 5,
  "totalProducts": 10,
  "message": "Java CRUD Portfolio - Public API"
}
```

---

## 🎯 **4. GraphQL Implementado**

### **O que é GraphQL?**

GraphQL é uma **linguagem de consulta** para APIs. Você descreve EXATAMENTE quais dados quer, e recebe SOMENTE isso.

### **Endpoint GraphQL**

**URL:** `POST /graphql`

### **4.1 Query: Listar Usuários**

**Query GraphQL:**
```graphql
query {
  users {
    id
    name
    email
  }
}
```

**Resposta:**
```json
{
  "data": {
    "users": [
      {
        "id": "1",
        "name": "João Silva",
        "email": "joao@example.com"
      },
      {
        "id": "2",
        "name": "Maria Santos",
        "email": "maria@example.com"
      }
    ]
  }
}
```

**🎉 Vantagem:** Se você só quer o nome, pode fazer:
```graphql
query {
  users {
    name
  }
}
```

E receberá APENAS os nomes!

---

### **4.2 Query: Buscar Usuário por ID**

**Query GraphQL:**
```graphql
query {
  user(id: 1) {
    name
    email
  }
}
```

**Resposta:**
```json
{
  "data": {
    "user": {
      "name": "João Silva",
      "email": "joao@example.com"
    }
  }
}
```

---

### **4.3 Query: Listar Produtos**

**Query GraphQL:**
```graphql
query {
  products {
    id
    name
    price
    quantity
  }
}
```

**Resposta:**
```json
{
  "data": {
    "products": [
      {
        "id": "1",
        "name": "Smartphone Samsung Galaxy S23",
        "price": 2999.99,
        "quantity": 15
      },
      {
        "id": "2",
        "name": "Notebook Dell Inspiron",
        "price": 3499.99,
        "quantity": 8
      }
    ]
  }
}
```

**🎉 Vantagem:** NÃO buscou `description` e `category` porque não foram solicitados!

---

### **4.4 Query: Produtos por Categoria**

**Query GraphQL:**
```graphql
query {
  productsByCategory(category: "ELETRONICOS") {
    name
    price
  }
}
```

**Resposta:**
```json
{
  "data": {
    "productsByCategory": [
      {
        "name": "Smartphone Samsung Galaxy S23",
        "price": 2999.99
      },
      {
        "name": "Smart TV LG 55\"",
        "price": 2499.99
      }
    ]
  }
}
```

---

### **4.5 Query Avançada: Múltiplos Recursos de Uma Vez**

**O PODER DO GRAPHQL!** 🚀

**Query GraphQL:**
```graphql
query {
  usuario: user(id: 1) {
    name
    email
  }
  produtos: products {
    name
    price
  }
  endereco: address(cep: "01310100") {
    logradouro
    bairro
    localidade
  }
}
```

**Resposta:**
```json
{
  "data": {
    "usuario": {
      "name": "João Silva",
      "email": "joao@example.com"
    },
    "produtos": [
      {
        "name": "Smartphone Samsung Galaxy S23",
        "price": 2999.99
      }
    ],
    "endereco": {
      "logradouro": "Avenida Paulista",
      "bairro": "Bela Vista",
      "localidade": "São Paulo"
    }
  }
}
```

**🎉 COM REST:** Precisaria fazer **3 requisições** separadas!

**✅ COM GRAPHQL:** **1 única requisição** busca tudo!

---

## 🧪 **5. Como Testar**

### **5.1 Testando REST API**

#### **Opção 1: Navegador**

Abra o navegador e acesse:

```
http://localhost:8080/api/public/users
http://localhost:8080/api/public/products
http://localhost:8080/api/public/stats
```

#### **Opção 2: PowerShell (curl)**

```powershell
# Listar usuários
Invoke-RestMethod -Uri "http://localhost:8080/api/public/users" -Method Get | ConvertTo-Json

# Listar produtos
Invoke-RestMethod -Uri "http://localhost:8080/api/public/products" -Method Get | ConvertTo-Json

# Estatísticas
Invoke-RestMethod -Uri "http://localhost:8080/api/public/stats" -Method Get | ConvertTo-Json
```

---

### **5.2 Testando GraphQL**

#### **Opção 1: GraphiQL (Interface Web)** 🎨

1. Acesse: `http://localhost:8080/graphiql`
2. Digite sua query no editor
3. Clique no botão "Play" ▶️
4. Veja a resposta!

#### **Opção 2: PowerShell**

```powershell
# Query simples
$query = '{"query":"{ users { name email } }"}'
Invoke-RestMethod -Uri "http://localhost:8080/graphql" -Method Post -Body $query -ContentType "application/json"

# Query com argumentos
$query = '{"query":"{ user(id: 1) { name email } }"}'
Invoke-RestMethod -Uri "http://localhost:8080/graphql" -Method Post -Body $query -ContentType "application/json"
```

---

## 📍 **6. Integração com API Externa (ViaCEP)**

### **O que é ViaCEP?**

API **pública GRATUITA** para consultar endereços brasileiros por CEP.

**Site oficial:** https://viacep.com.br/

### **REST API: Consultar CEP**

**Endpoint:** `GET /api/public/cep/{cep}`

**Exemplo:**
```
http://localhost:8080/api/public/cep/01310-100
http://localhost:8080/api/public/cep/01310100
```

**Resposta:**
```json
{
  "cep": "01310-100",
  "logradouro": "Avenida Paulista",
  "complemento": "até 610 - lado par",
  "bairro": "Bela Vista",
  "localidade": "São Paulo",
  "uf": "SP",
  "ibge": "3550308",
  "gia": "1004",
  "ddd": "11",
  "siafi": "7107"
}
```

### **GraphQL: Consultar CEP**

**Query:**
```graphql
query {
  address(cep: "01310100") {
    logradouro
    bairro
    localidade
    uf
  }
}
```

**Resposta:**
```json
{
  "data": {
    "address": {
      "logradouro": "Avenida Paulista",
      "bairro": "Bela Vista",
      "localidade": "São Paulo",
      "uf": "SP"
    }
  }
}
```

**🎉 Vantagem GraphQL:** Retorna APENAS os campos solicitados (logradouro, bairro, localidade, uf)!

---

## 🔄 **7. Comparação Laravel vs Spring Boot**

### **7.1 REST API**

#### **Laravel (routes/api.php)**
```php
<?php

use Illuminate\Support\Facades\Route;
use App\Http\Resources\UserResource;
use App\Http\Resources\ProductResource;
use App\Models\User;
use App\Models\Product;

// Listar usuários
Route::get('/users', function() {
    return UserResource::collection(User::all());
});

// Buscar usuário por ID
Route::get('/users/{id}', function($id) {
    $user = User::findOrFail($id);
    return new UserResource($user);
});

// Listar produtos
Route::get('/products', function() {
    return ProductResource::collection(Product::all());
});

// Integração com API externa (ViaCEP)
Route::get('/cep/{cep}', function($cep) {
    $response = Http::get("https://viacep.com.br/ws/{$cep}/json/");
    return $response->json();
});
```

#### **Laravel Resource (UserResource.php)**
```php
<?php

namespace App\Http\Resources;

use Illuminate\Http\Resources\Json\JsonResource;

class UserResource extends JsonResource
{
    public function toArray($request)
    {
        return [
            'id' => $this->id,
            'name' => $this->name,
            'email' => $this->email,
            // Senha NÃO é exposta!
        ];
    }
}
```

#### **Spring Boot (PublicApiController.java)**
```java
@RestController
@RequestMapping("/api/public")
public class PublicApiController {
    
    @Autowired
    private UserRepository userRepository;
    
    @GetMapping("/users")
    public ResponseEntity<List<UserPublicDTO>> getUsers() {
        List<User> users = userRepository.findAll();
        List<UserPublicDTO> userDTOs = users.stream()
            .map(user -> new UserPublicDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
            ))
            .collect(Collectors.toList());
        return ResponseEntity.ok(userDTOs);
    }
}
```

#### **Spring Boot DTO (UserPublicDTO.java)**
```java
public record UserPublicDTO(
    Long id,
    String name,
    String email
) {}
```

---

### **7.2 GraphQL**

#### **Laravel (usando lighthouse-php/lighthouse)**

**1. Schema (schema.graphql)**
```graphql
type User {
    id: ID!
    name: String!
    email: String!
}

type Query {
    users: [User!]! @all
    user(id: ID!): User @find
}
```

**2. Configuração (config/lighthouse.php)**
```php
return [
    'schema' => [
        'register' => base_path('graphql/schema.graphql'),
    ],
];
```

#### **Spring Boot (usando spring-boot-starter-graphql)**

**1. Schema (schema.graphqls)**
```graphql
type User {
    id: ID!
    name: String!
    email: String!
}

type Query {
    users: [User!]!
    user(id: ID!): User
}
```

**2. Resolver (GraphQLResolver.java)**
```java
@Controller
public class GraphQLResolver {
    
    @Autowired
    private UserRepository userRepository;
    
    @QueryMapping
    public List<UserPublicDTO> users() {
        return userRepository.findAll()
            .stream()
            .map(user -> new UserPublicDTO(...))
            .collect(Collectors.toList());
    }
    
    @QueryMapping
    public UserPublicDTO user(@Argument Long id) {
        return userRepository.findById(id)
            .map(user -> new UserPublicDTO(...))
            .orElse(null);
    }
}
```

---

## 📚 **8. Conceitos Importantes**

### **8.1 DTO (Data Transfer Object)**

**O que é?** Objeto usado para transferir dados entre camadas

**Por que usar?**
- ✅ Segurança: Esconde campos sensíveis (senha, tokens)
- ✅ Controle: Define exatamente o que expor na API
- ✅ Desacoplamento: Mudanças no model não afetam a API

**Laravel:** `UserResource` class
**Spring Boot:** `UserPublicDTO` record

---

### **8.2 Over-fetching vs Under-fetching**

#### **Over-fetching (Problema do REST)**
```
Você precisa: name, email
REST retorna: id, name, email, password, role, createdAt, updatedAt, etc
❌ Desperdiça banda e processamento
```

#### **Under-fetching (Problema do REST)**
```
Você precisa: user + products + address
REST: Faz 3 requisições separadas
❌ Lento e ineficiente
```

#### **GraphQL resolve ambos!**
```
Você pede: name, email
GraphQL retorna: name, email
✅ Eficiente!

Você pede: user + products + address
GraphQL: 1 única requisição busca tudo
✅ Rápido!
```

---

## 🎯 **9. Quando Usar Cada Um?**

### **Use REST quando:**
- ✅ API simples com poucos endpoints
- ✅ Cache HTTP é importante
- ✅ Equipe não tem experiência com GraphQL
- ✅ Padrão REST já é bem estabelecido no projeto

### **Use GraphQL quando:**
- ✅ Clientes precisam de dados flexíveis
- ✅ Múltiplos tipos de clientes (mobile, web, desktop)
- ✅ Quer evitar over-fetching
- ✅ Precisa buscar dados relacionados em uma única chamada

---

## 🏁 **10. Resumo Final**

| Aspecto | REST | GraphQL |
|---|---|---|
| **Facilidade** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ |
| **Flexibilidade** | ⭐⭐ | ⭐⭐⭐⭐⭐ |
| **Performance** | ⭐⭐⭐ | ⭐⭐⭐⭐ |
| **Cache** | ⭐⭐⭐⭐⭐ | ⭐⭐ |
| **Documentação** | ⭐⭐⭐ | ⭐⭐⭐⭐⭐ |

---

## 🚀 **URLs Importantes**

```
🌐 Aplicação: http://localhost:8080
🔐 Login: http://localhost:8080/auth/login
📊 H2 Console: http://localhost:8080/h2-console

📡 REST APIs:
http://localhost:8080/api/public/users
http://localhost:8080/api/public/products
http://localhost:8080/api/public/stats
http://localhost:8080/api/public/cep/01310100

🎯 GraphQL:
http://localhost:8080/graphql (POST)
http://localhost:8080/graphiql (Interface Web)
```

---

**✅ Projeto completo com:**
- 3 APIs REST públicas
- 5 Queries GraphQL
- 1 Integração com API externa (ViaCEP)
- DTOs para segurança
- Documentação completa
- Comparações com Laravel

**🎓 Aprenda praticando!** 🚀
