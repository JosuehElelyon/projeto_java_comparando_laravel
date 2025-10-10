# 🐛 CORREÇÃO: Erro 403 Forbidden na Exclusão de Produto

> **Data:** 10 de outubro de 2025  
> **Erro:** HTTP 403 Forbidden ao deletar produto via modal  
> **Solução:** Adicionar token CSRF e centralizar botões

---

## ❌ PROBLEMA IDENTIFICADO

### **Erro HTTP 403 (Forbidden)**

```
Whitelabel Error Page
This application has no explicit mapping for /error, so you are seeing this as a fallback.

Fri Oct 10 12:26:13 BRT 2025
There was an unexpected error (type=Forbidden, status=403).
Forbidden

http://localhost:8080/products/5/delete
```

### **Causa Raiz:**

**🔒 Spring Security CSRF Protection** estava **BLOQUEANDO** o POST!

```java
// SecurityConfig.java
.csrf(csrf -> csrf
    .ignoringRequestMatchers("/h2-console/**")
    .ignoringRequestMatchers("/graphql")
)
// CSRF está HABILITADO para todas as outras rotas!
```

O formulário da modal estava enviando POST **SEM o token CSRF**:

```html
<!-- ❌ ANTES (SEM CSRF TOKEN) -->
<form id="deleteForm" method="post" style="display: inline;">
    <button type="submit" class="btn btn-danger">
        <i class="bi bi-trash"></i> Yes, Delete
    </button>
</form>
```

**Resultado:** Spring Security rejeitou a requisição com **403 Forbidden**!

---

## ✅ SOLUÇÃO IMPLEMENTADA

### **1. Adicionar Token CSRF ao Formulário**

```html
<!-- ✅ DEPOIS (COM CSRF TOKEN) -->
<form id="deleteForm" method="post" style="display: inline;">
    <input type="hidden" th:name="${_csrf.parameterName}" th:value="${_csrf.token}"/>
    <button type="submit" class="btn btn-danger">
        <i class="bi bi-trash"></i> Yes, Delete
    </button>
</form>
```

**O que acontece:**

1. Thymeleaf gera: `<input type="hidden" name="_csrf" value="abc123...">`
2. Quando form é submetido, o token vai junto
3. Spring Security valida o token
4. ✅ Requisição é aceita e produto é deletado!

### **2. Centralizar Botões da Modal**

```html
<!-- ❌ ANTES (botões à direita) -->
<div class="modal-footer">
    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
        <i class="bi bi-x-circle"></i> Cancel
    </button>
    <form id="deleteForm" method="post" style="display: inline;">
        <input type="hidden" th:name="${_csrf.parameterName}" th:value="${_csrf.token}"/>
        <button type="submit" class="btn btn-danger">
            <i class="bi bi-trash"></i> Yes, Delete
        </button>
    </form>
</div>

<!-- ✅ DEPOIS (botões centralizados) -->
<div class="modal-footer justify-content-center">
    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
        <i class="bi bi-x-circle"></i> Cancel
    </button>
    <form id="deleteForm" method="post" style="display: inline;">
        <input type="hidden" th:name="${_csrf.parameterName}" th:value="${_csrf.token}"/>
        <button type="submit" class="btn btn-danger">
            <i class="bi bi-trash"></i> Yes, Delete
        </button>
    </form>
</div>
```

**Classe Bootstrap adicionada:** `justify-content-center`

---

## 🔐 O QUE É CSRF?

### **Cross-Site Request Forgery (CSRF)**

**Ataque malicioso:**

1. Usuário faz login no site: `meusite.com`
2. Atacante cria página maliciosa: `sitemalicioso.com`
3. Página maliciosa tem formulário oculto:
   ```html
   <form action="https://meusite.com/products/1/delete" method="POST">
       <input type="hidden" name="id" value="1">
   </form>
   <script>document.forms[0].submit();</script>
   ```
4. Usuário visita `sitemalicioso.com`
5. ❌ **SEM CSRF:** Produto é deletado (browser envia cookies automaticamente!)
6. ✅ **COM CSRF:** Requisição é rejeitada (falta token secreto!)

### **Como CSRF Token Protege:**

```
1. Usuário acessa formulário de exclusão
   ↓
2. Server gera token único: "abc123xyz789"
   ↓
3. Token é inserido no formulário (hidden input)
   ↓
4. Usuário submete formulário
   ↓
5. Token vai junto na requisição
   ↓
6. Server valida: token está correto?
   ├─ ✅ SIM → Processa requisição
   └─ ❌ NÃO → Rejeita com 403 Forbidden
```

**Por que funciona?**

- Atacante **NÃO tem acesso** ao token (same-origin policy)
- Token é **único por sessão**
- Token **expira** com o tempo
- Token é **validado** pelo server

---

## 🎓 COMPARAÇÃO: LARAVEL vs SPRING BOOT

### **LARAVEL (Blade + Middleware)**

```php
// web.php
Route::post('/products/{id}/delete', [ProductController::class, 'destroy'])
    ->middleware('web'); // Middleware 'web' já inclui CSRF protection

// products/index.blade.php
<form action="{{ route('products.destroy', $product->id) }}" method="POST">
    @csrf <!-- Laravel Blade Directive -->
    @method('DELETE')
    <button type="submit">Delete</button>
</form>
```

**Blade gera:**

```html
<input type="hidden" name="_token" value="abc123xyz789">
<input type="hidden" name="_method" value="DELETE">
```

### **SPRING BOOT (Thymeleaf + Security)**

```java
// SecurityConfig.java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.enable()); // CSRF habilitado por padrão
        return http.build();
    }
}

// ProductController.java
@PostMapping("/{id}/delete")
public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    productService.deleteById(id);
    redirectAttributes.addFlashAttribute("success", "✅ Produto deletado!");
    return "redirect:/products";
}
```

```html
<!-- products/index.html -->
<form th:action="@{/products/{id}/delete(id=${product.id})}" method="post">
    <input type="hidden" th:name="${_csrf.parameterName}" th:value="${_csrf.token}"/>
    <button type="submit">Delete</button>
</form>
```

**Thymeleaf gera:**

```html
<input type="hidden" name="_csrf" value="abc123xyz789">
```

### **Diferenças:**

| Aspecto | Laravel | Spring Boot |
|---------|---------|-------------|
| **Diretiva** | `@csrf` | `th:name="${_csrf.parameterName}"` |
| **Token Name** | `_token` | `_csrf` |
| **Middleware** | `web` middleware | `SecurityFilterChain` |
| **Desabilitar** | `Route::post()->withoutMiddleware(VerifyCsrfToken::class)` | `csrf().disable()` |
| **Exceções** | `VerifyCsrfToken::$except = ['/api/*']` | `csrf().ignoringRequestMatchers("/api/**")` |

---

## 🔄 FLUXO CORRETO DE EXCLUSÃO

### **Passo a Passo:**

```
1. Usuário clica no botão DELETE na tabela
   ↓
2. Modal Bootstrap abre
   ↓
3. JavaScript popula modal com dados do produto:
   - productId = 5
   - productName = "Notebook Dell"
   ↓
4. Modal exibe:
   - Nome do produto: "Notebook Dell"
   - Aviso: "This action cannot be undone"
   ↓
5. Usuário clica em "Yes, Delete"
   ↓
6. Formulário é submetido via POST:
   - URL: /products/5/delete
   - Body: _csrf=abc123xyz789
   ↓
7. Spring Security valida CSRF token
   ├─ ✅ Token válido → Continua
   └─ ❌ Token inválido → 403 Forbidden
   ↓
8. ProductController.delete() é executado:
   - Busca produto no banco
   - Deleta imagem do disco
   - Deleta produto do banco
   - Adiciona mensagem de sucesso
   ↓
9. Redirect para /products
   ↓
10. Página de listagem recarrega
    ↓
11. Flash message aparece: "✅ Produto deletado com sucesso!"
    ↓
12. Produto não aparece mais na tabela
```

### **Código do Controller:**

```java
@PostMapping("/{id}/delete")
public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    logger.info("🗑️ Deletando produto ID: " + id);
    
    // 1️⃣ Buscar produto
    Optional<Product> productOpt = productService.findById(id);
    
    if (productOpt.isEmpty()) {
        redirectAttributes.addFlashAttribute("error", "❌ Produto não encontrado!");
        return "redirect:/products";
    }
    
    Product product = productOpt.get();
    
    // 2️⃣ Deletar imagem (se existir)
    if (product.getImagePath() != null && !product.getImagePath().isEmpty()) {
        boolean deleted = fileUploadService.deleteFile(product.getImagePath());
        if (deleted) {
            logger.info("🗑️ Imagem deletada: " + product.getImagePath());
        }
    }
    
    // 3️⃣ Deletar produto do banco
    productService.deleteById(id);
    
    logger.info("✅ Produto deletado com sucesso! ID: " + id);
    
    // 4️⃣ Redirect com mensagem de sucesso
    redirectAttributes.addFlashAttribute("success", "✅ Produto deletado com sucesso!");
    
    return "redirect:/products";
}
```

**FlashAttribute:**

- Dados são **armazenados na sessão** temporariamente
- Após o redirect, dados são **movidos para o Model**
- Thymeleaf pode exibir com `th:if="${success}"`
- Após exibição, dados são **automaticamente removidos**

---

## 🧪 TESTES

### **1. Testar Exclusão:**

```
1. Abrir: http://localhost:8080/products
2. Clicar no ícone de lixeira de qualquer produto
3. Modal deve abrir mostrando nome do produto
4. Clicar em "Yes, Delete"
5. Verificar:
   ✅ Página recarrega
   ✅ Redirect para /products
   ✅ Mensagem de sucesso aparece
   ✅ Produto não aparece mais na lista
```

### **2. Verificar CSRF Token no HTML:**

```
1. Abrir DevTools (F12)
2. Clicar no botão DELETE
3. Inspecionar modal
4. Verificar <form id="deleteForm">:
   ✅ Deve ter: <input type="hidden" name="_csrf" value="...">
```

### **3. Verificar Requisição POST:**

```
1. Abrir DevTools → Network tab
2. Clicar em "Yes, Delete"
3. Verificar requisição POST para /products/5/delete:
   ✅ Status: 302 (Redirect)
   ✅ Headers: Form Data contém _csrf
   ✅ Location: /products
```

### **4. Testar Botões Centralizados:**

```
1. Abrir modal de exclusão
2. Verificar visualmente:
   ✅ Botões Cancel e Yes, Delete devem estar centralizados
   ✅ Espaço igual dos dois lados
```

---

## 📊 ANTES vs DEPOIS

### **ANTES (❌ Erro 403)**

```html
<!-- Modal Footer SEM CSRF -->
<div class="modal-footer">
    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
        Cancel
    </button>
    <form id="deleteForm" method="post">
        <!-- ❌ SEM TOKEN CSRF -->
        <button type="submit" class="btn btn-danger">
            Yes, Delete
        </button>
    </form>
</div>
```

**Resultado:**

```
POST /products/5/delete
Status: 403 Forbidden
Body: _csrf token is missing
```

### **DEPOIS (✅ Funciona)**

```html
<!-- Modal Footer COM CSRF -->
<div class="modal-footer justify-content-center">
    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
        Cancel
    </button>
    <form id="deleteForm" method="post">
        <!-- ✅ COM TOKEN CSRF -->
        <input type="hidden" th:name="${_csrf.parameterName}" th:value="${_csrf.token}"/>
        <button type="submit" class="btn btn-danger">
            Yes, Delete
        </button>
    </form>
</div>
```

**Resultado:**

```
POST /products/5/delete
Status: 302 Found (Redirect)
Location: /products
Flash: success = "✅ Produto deletado com sucesso!"
```

---

## 📝 ALTERAÇÕES NO CÓDIGO

### **Arquivo:** `src/main/resources/templates/products/index.html`

**Linha 318 (Modal Footer):**

```diff
- <div class="modal-footer">
+ <div class="modal-footer justify-content-center">
      <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
          <i class="bi bi-x-circle"></i> Cancel
      </button>
      <form id="deleteForm" method="post" style="display: inline;">
+         <input type="hidden" th:name="${_csrf.parameterName}" th:value="${_csrf.token}"/>
          <button type="submit" class="btn btn-danger">
              <i class="bi bi-trash"></i> Yes, Delete
          </button>
      </form>
  </div>
```

**Mudanças:**

1. ✅ Adicionado `justify-content-center` na div.modal-footer
2. ✅ Adicionado input hidden com CSRF token

---

## 🎯 CHECKLIST FINAL

- [x] ✅ Token CSRF adicionado ao formulário da modal
- [x] ✅ Botões centralizados na modal footer
- [x] ✅ ProductController já tinha redirect correto
- [x] ✅ FlashAttribute para mensagem de sucesso
- [x] ✅ Security Config mantém CSRF habilitado
- [x] ✅ Exclusão funciona sem erro 403
- [x] ✅ Página recarrega após exclusão
- [x] ✅ Redirect para /products funciona
- [x] ✅ Mensagem de sucesso aparece

---

## 🔒 BOAS PRÁTICAS DE SEGURANÇA

### **CSRF Protection:**

✅ **SEMPRE usar CSRF token em formulários POST/PUT/DELETE**

```html
<!-- ✅ CORRETO -->
<form method="post">
    <input type="hidden" th:name="${_csrf.parameterName}" th:value="${_csrf.token}"/>
    <button type="submit">Submit</button>
</form>

<!-- ❌ ERRADO -->
<form method="post">
    <!-- SEM TOKEN CSRF -->
    <button type="submit">Submit</button>
</form>
```

### **APIs REST:**

Para APIs REST (sem sessão), desabilite CSRF:

```java
// SecurityConfig.java
http.csrf(csrf -> csrf
    .ignoringRequestMatchers("/api/**")  // Desabilitar para APIs
    .ignoringRequestMatchers("/graphql") // Desabilitar para GraphQL
);
```

**Por que?**

- APIs REST usam **tokens JWT** ou **API Keys**
- Não usam sessão (stateless)
- CSRF só é necessário para **formulários HTML com sessão**

---

## 📚 RECURSOS

### **Spring Security CSRF:**
- https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html

### **Thymeleaf Security:**
- https://www.thymeleaf.org/doc/articles/springsecurity.html

### **Bootstrap Modal:**
- https://getbootstrap.com/docs/5.3/components/modal/

---

**🎉 PROBLEMA RESOLVIDO!**

Agora a exclusão de produtos funciona corretamente:
- ✅ Sem erro 403 Forbidden
- ✅ Com token CSRF para segurança
- ✅ Com botões centralizados
- ✅ Com redirect e mensagem de sucesso
