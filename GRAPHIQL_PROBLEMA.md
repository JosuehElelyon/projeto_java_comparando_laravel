# ⚠️ Problema com GraphiQL Nativo do Spring Boot

## 🔍 O que aconteceu?

Ao acessar `http://localhost:8080/graphiql?path=/graphql`, você encontrou os seguintes erros:

```
Access to script at 'https://unpkg.com/@graphiql/plugin-explorer@5.1.1/dist/index.umd.js'
from origin 'http://localhost:8080' has been blocked by CORS policy

GET https://unpkg.com/@graphiql/plugin-explorer@5.1.1/dist/index.umd.js 
net::ERR_FAILED 404 (Not Found)

Uncaught ReferenceError: GraphiQL is not defined
```

---

## 🤔 Por que isso acontece?

### **1. Dependência de CDN Externo**
O **GraphiQL** fornecido nativamente pelo Spring Boot tenta carregar scripts JavaScript de CDNs externos (como `unpkg.com`), especificamente:

- `@graphiql/plugin-explorer`
- Bibliotecas React
- CSS e outros recursos

### **2. Problemas Comuns**

**A) Versão não encontrada (404):**
```
GET https://unpkg.com/@graphiql/plugin-explorer@5.1.1/dist/index.umd.js 
404 (Not Found)
```
- A versão específica do plugin pode não existir mais no CDN
- O caminho do arquivo pode ter mudado

**B) Bloqueio CORS:**
```
Access-Control-Allow-Origin header is not present
```
- Mesmo que o arquivo exista, o CDN pode bloquear o acesso
- Navegadores modernos aplicam políticas CORS rigorosas

**C) Falha em cadeia:**
```
Uncaught ReferenceError: GraphiQL is not defined
```
- Como os scripts não carregaram, a biblioteca GraphiQL não foi inicializada
- Todos os componentes dependentes falham

### **3. Não é culpa da nossa configuração!**

✅ Nossa configuração CORS está **correta** (veja `GraphQLConfig.java`)  
✅ Nossa API GraphQL está **funcionando perfeitamente**  
✅ O problema é **exclusivo** do GraphiQL nativo do Spring Boot

---

## ✅ Solução: Interface Customizada

### **Usamos uma interface customizada** que:

✅ **Não depende de CDNs externos**  
✅ **Funciona offline**  
✅ **É mais didática** (mostra queries pré-prontas)  
✅ **Inclui exemplos REST e GraphQL lado a lado**  
✅ **Tem design moderno** (Bootstrap 5)

### **Como acessar:**

```
http://localhost:8080/api-tester.html
```

---

## 📚 Comparação com Laravel

### **Laravel: GraphQL Playground/GraphiQL**

No Laravel, ao usar pacotes como `rebing/graphql-laravel` ou `nuwave/lighthouse`, você também pode enfrentar problemas similares:

```php
// config/graphql.php
'graphiql' => [
    'enabled' => env('ENABLE_GRAPHIQL', true),
    'view' => 'graphql::graphiql', // View customizável!
],
```

**Problema similar:**
```php
// resources/views/vendor/graphql/graphiql.blade.php
<script src="https://unpkg.com/graphiql/graphiql.min.js"></script>
<!-- ⚠️ Mesma dependência problemática de CDN! -->
```

**Solução no Laravel:**
```php
// Criar view customizada
php artisan vendor:publish --provider="Rebing\GraphQL\GraphQLServiceProvider" --tag=views

// Editar: resources/views/vendor/graphql/graphiql.blade.php
// Incluir scripts localmente ou usar alternativa
```

---

## 🎯 Alternativas Profissionais

### **1. Altair GraphQL Client** (Recomendado para Produção)
```html
<!-- Versão embarcada no projeto -->
<link rel="stylesheet" href="/css/altair.min.css">
<script src="/js/altair.min.js"></script>
```

**Vantagens:**
- ✅ Auto-completar inteligente
- ✅ Histórico de queries
- ✅ Variáveis e headers customizáveis
- ✅ Themes e plugins

### **2. GraphQL Voyager** (Visualização de Schema)
```html
<!-- Para visualizar relações do schema -->
<script src="https://cdn.jsdelivr.net/npm/graphql-voyager/dist/voyager.min.js"></script>
```

### **3. Apollo Studio** (SaaS)
- Interface web hospedada (não requer instalação)
- Ideal para equipes
- Integração com CI/CD

---

## 🔧 Configurações Aplicadas

### **1. Desabilitamos o GraphiQL nativo:**

```properties
# application.properties
spring.graphql.graphiql.enabled=false
```

### **2. Mantivemos o endpoint GraphQL funcional:**

```properties
spring.graphql.path=/graphql
spring.graphql.schema.locations=classpath:graphql/**
spring.graphql.schema.introspection.enabled=true
```

### **3. CSRF e CORS configurados:**

```java
// SecurityConfig.java
.csrf(csrf -> csrf
    .ignoringRequestMatchers("/graphql"))
```

```java
// GraphQLConfig.java
@Bean
public CorsFilter corsFilter() {
    CorsConfiguration config = new CorsConfiguration();
    config.addAllowedOriginPattern("*");
    config.addAllowedMethod("POST");
    // ...
}
```

---

## 🧪 Como Testar Agora

### **1. Abra o testador customizado:**
```
http://localhost:8080/api-tester.html
```

### **2. Teste queries pré-prontas:**
- Clique em "Users (apenas name)"
- Clique em "Products (name + price)"
- Clique em "Produtos ELETRONICOS"
- Clique em "Query Múltipla!"

### **3. Teste queries customizadas:**

**Exemplo 1: Buscar usuário específico**
```graphql
query {
  user(id: 1) {
    id
    name
    email
  }
}
```

**Exemplo 2: Produtos por categoria**
```graphql
query {
  productsByCategory(category: "Eletrônicos") {
    name
    price
    stock
  }
}
```

**Exemplo 3: Query múltipla com aliases**
```graphql
query {
  eletronicos: productsByCategory(category: "Eletrônicos") {
    name
    price
  }
  
  livros: productsByCategory(category: "Livros") {
    name
    price
  }
  
  usuarios: users {
    name
    email
  }
}
```

**Exemplo 4: Buscar CEP (integração externa)**
```graphql
query {
  address(cep: "01310100") {
    cep
    logradouro
    bairro
    localidade
    uf
  }
}
```

---

## 📖 Lições Aprendidas

### **1. Dependências Externas são Arriscadas**

**Problema:**
- CDNs podem ficar offline
- Versões podem ser removidas
- Performance depende da internet

**Solução:**
- Hospedar recursos localmente
- Usar ferramentas que não dependem de CDN
- Ter fallbacks

### **2. CORS ≠ Nosso Problema**

Quando você vê:
```
blocked by CORS policy
```

Pergunte:
- É um recurso **nosso** ou **externo**?
- Se externo: **não temos controle**
- Se nosso: verificar configuração CORS

### **3. GraphiQL é Opcional**

- GraphiQL é apenas uma **ferramenta de desenvolvimento**
- A **API GraphQL** funciona **independente** do GraphiQL
- Em produção, geralmente **desabilitamos** interfaces de teste

---

## 🎓 Comparação Didática

| Aspecto | Spring Boot (Java) | Laravel (PHP) |
|---------|-------------------|---------------|
| **Interface Nativa** | GraphiQL (problemas CDN) | GraphQL Playground |
| **Configuração** | `spring.graphql.graphiql.enabled` | `config/graphql.php` |
| **Customização** | HTML + JavaScript | Blade Template |
| **Alternativas** | Altair, Voyager | GraphiQL, Altair |
| **Produção** | Desabilitar | Desabilitar |

---

## 📦 Estrutura do Projeto

```
src/
├── main/
│   ├── java/
│   │   └── com/portfolio/crud/
│   │       ├── config/
│   │       │   ├── SecurityConfig.java      (CSRF/CORS para /graphql)
│   │       │   └── GraphQLConfig.java       (CORS customizado)
│   │       └── graphql/
│   │           └── GraphQLResolver.java     (Queries)
│   └── resources/
│       ├── application.properties           (graphiql.enabled=false)
│       ├── graphql/
│       │   └── schema.graphqls             (Schema GraphQL)
│       └── static/
│           └── api-tester.html             (Interface customizada ✅)
```

---

## 🚀 Próximos Passos

### **Se quiser melhorar ainda mais:**

1. **Adicionar Altair embarcado:**
```bash
# Baixar Altair standalone
# Adicionar em src/main/resources/static/
```

2. **Criar visualizador de schema:**
```graphql
# Usar GraphQL Voyager
# Mostrar relações entre tipos
```

3. **Adicionar autenticação JWT:**
```java
// Para APIs públicas em produção
@Configuration
public class JwtConfig {
    // JWT tokens ao invés de sessão
}
```

4. **Documentação automática:**
```java
// Gerar documentação a partir do schema
// Similar ao Swagger para REST
```

---

## 💡 Conclusão

❌ **GraphiQL nativo:** Problemas com CDN externo (unpkg.com)  
✅ **Nossa interface:** Funciona perfeitamente, sem dependências externas  
✅ **API GraphQL:** 100% funcional e pronta para produção  

**Use:** `http://localhost:8080/api-tester.html` 🎯

---

## 📚 Referências

- [Spring GraphQL Documentation](https://docs.spring.io/spring-graphql/docs/current/reference/html/)
- [GraphiQL GitHub Issues](https://github.com/graphql/graphiql/issues)
- [Altair GraphQL Client](https://altairgraphql.dev/)
- [GraphQL Voyager](https://graphql-kit.com/graphql-voyager/)
- [Laravel GraphQL](https://lighthouse-php.com/)
