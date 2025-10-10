# 🔐 Implementação das 3 Camadas de Segurança - Roles e Permissões

## 📚 Para quem tem Dislexia - Explicação Visual e Didática

Imagine a segurança como **3 portões** que protegem sua casa:

```
👤 FUNCIONÁRIO tenta deletar produto
    ↓
🚪 PORTÃO 1: VIEW (tela) - Botão de deletar ESCONDIDO
    ↓ (se hackear o HTML e mostrar o botão)
🚪 PORTÃO 2: ROTA (SecurityConfig) - URL /products/1/delete BLOQUEADA
    ↓ (se descobrir a URL e tentar acessar direto)
🚪 PORTÃO 3: CONTROLLER (método) - @PreAuthorize NEGA ACESSO
    ↓
❌ ACESSO NEGADO - Spring Security retorna erro 403 Forbidden
```

---

## 🎯 O que Implementamos Nesta Etapa

### ✅ CAMADA 1: SecurityConfig (Proteção de Rotas)

**Arquivo:** `src/main/java/com/portfolio/crud/config/SecurityConfig.java`

#### 🔹 Laravel Equivalente:
```php
// routes/web.php

// Rotas públicas (sem autenticação)
Route::get('/products', [ProductController::class, 'index']);

// Rotas autenticadas
Route::middleware('auth')->group(function() {
    
    // Só ADMIN pode gerenciar usuários
    Route::middleware('role:admin')->group(function() {
        Route::resource('users', UserController::class);
    });
    
    // ADMIN e GESTOR podem deletar produtos
    Route::delete('/products/{id}', [ProductController::class, 'destroy'])
        ->middleware('role:admin|gestor');
    
    // Qualquer usuário autenticado pode ver/criar/editar produtos
    Route::get('/products/create', [ProductController::class, 'create']);
    Route::post('/products', [ProductController::class, 'store']);
    Route::get('/products/{id}/edit', [ProductController::class, 'edit']);
});
```

#### 🔹 Spring Boot:
```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // 🔐 Habilita @PreAuthorize
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authorize -> authorize
                // ═══ ROTAS PÚBLICAS ═══
                .requestMatchers("/css/**", "/uploads/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/auth/login", "/auth/register").permitAll()
                
                // ═══ ROTAS EXCLUSIVAS PARA ADMIN ═══
                .requestMatchers("/users/**").hasRole("ADMIN")
                
                // ═══ ROTAS PARA ADMIN E GESTOR ═══
                .requestMatchers("/products/*/delete").hasAnyRole("ADMIN", "GESTOR")
                
                // ═══ ROTAS AUTENTICADAS ═══
                .requestMatchers("/products/**").authenticated()
                .anyRequest().authenticated()
            )
            // ... configurações de login, session, etc
    }
}
```

#### 📊 Tabela Visual - O que cada Role pode acessar:

| Rota                       | FUNCIONÁRIO | GESTOR | ADMIN |
|----------------------------|-------------|--------|-------|
| `/products`                | ✅ Sim       | ✅ Sim  | ✅ Sim |
| `/products/create`         | ✅ Sim       | ✅ Sim  | ✅ Sim |
| `/products/1/edit`         | ✅ Sim       | ✅ Sim  | ✅ Sim |
| `/products/1/delete`       | ❌ **NÃO**   | ✅ Sim  | ✅ Sim |
| `/users`                   | ❌ **NÃO**   | ❌ **NÃO** | ✅ Sim |
| `/users/create`            | ❌ **NÃO**   | ❌ **NÃO** | ✅ Sim |

---

### ✅ CAMADA 2: Controller (Proteção de Método)

**Arquivo:** `src/main/java/com/portfolio/crud/controller/ProductController.java`

#### 🔹 Laravel Equivalente:
```php
class ProductController extends Controller
{
    // Deletar produto - só ADMIN e GESTOR
    public function destroy(Product $product)
    {
        // Usando Policy
        $this->authorize('delete', $product);
        
        // OU usando Gate
        if (! Gate::allows('delete-product')) {
            abort(403);
        }
        
        // Deletar imagem
        if ($product->image) {
            Storage::delete($product->image);
        }
        
        // Deletar produto
        $product->delete();
        
        return redirect()->route('products.index')
            ->with('success', 'Produto deletado com sucesso!');
    }
}
```

**Policy no Laravel** (`app/Policies/ProductPolicy.php`):
```php
class ProductPolicy
{
    public function delete(User $user, Product $product)
    {
        // Só ADMIN e GESTOR podem deletar
        return in_array($user->role, ['admin', 'gestor']);
    }
}
```

#### 🔹 Spring Boot:
```java
@Controller
@RequestMapping("/products")
public class ProductController {
    
    /**
     * 🗑️ DELETAR produto (e sua imagem) - APENAS ADMIN E GESTOR
     * 
     * URL: POST /products/1/delete
     */
    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')") // 🔐 Proteção de método
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        
        // 1. Buscar produto
        Optional<Product> productOpt = productService.findById(id);
        
        if (productOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "❌ Produto não encontrado!");
            return "redirect:/products";
        }
        
        Product product = productOpt.get();
        
        // 2. Deletar imagem (se existir)
        if (product.getImagePath() != null && !product.getImagePath().isEmpty()) {
            fileUploadService.deleteFile(product.getImagePath());
        }
        
        // 3. Deletar produto
        productService.delete(id);
        
        redirectAttributes.addFlashAttribute("success", "✅ Produto deletado com sucesso!");
        return "redirect:/products";
    }
}
```

#### 📊 Como Funciona @PreAuthorize:

```
1️⃣ Usuário FUNCIONÁRIO faz requisição POST /products/1/delete
    ↓
2️⃣ SecurityConfig verifica: rota bloqueada para FUNCIONARIO
    ↓
3️⃣ Spring Security retorna: 403 Forbidden
    ↓
4️⃣ Se tentar burlar (exemplo: API), @PreAuthorize bloqueia de novo
    ↓
5️⃣ Resultado: FUNCIONÁRIO NUNCA consegue deletar
```

---

### ✅ CAMADA 3: View (Proteção Visual) - PRÓXIMA ETAPA

**Arquivo:** `src/main/resources/templates/products/index.html`

#### 🔹 Laravel Equivalente (Blade):
```blade
<!-- resources/views/products/index.blade.php -->

@foreach($products as $product)
    <tr>
        <td>{{ $product->name }}</td>
        <td>{{ $product->price }}</td>
        <td>
            <a href="{{ route('products.edit', $product) }}" class="btn btn-primary">
                Editar
            </a>
            
            {{-- 🔐 Só mostra botão deletar para ADMIN e GESTOR --}}
            @can('delete', $product)
                <form method="POST" action="{{ route('products.destroy', $product) }}">
                    @csrf
                    @method('DELETE')
                    <button type="submit" class="btn btn-danger">Deletar</button>
                </form>
            @endcan
            
            {{-- Ou usando role: --}}
            @role('admin|gestor')
                <button class="btn btn-danger">Deletar</button>
            @endrole
        </td>
    </tr>
@endforeach
```

#### 🔹 Spring Boot (Thymeleaf):
```html
<!-- src/main/resources/templates/products/index.html -->

<tr th:each="product : ${products}">
    <td th:text="${product.name}"></td>
    <td th:text="${product.price}"></td>
    <td>
        <a th:href="@{/products/{id}/edit(id=${product.id})}" class="btn btn-primary">
            Editar
        </a>
        
        <!-- 🔐 Só mostra botão deletar para ADMIN e GESTOR -->
        <form th:action="@{/products/{id}/delete(id=${product.id})}" 
              method="post" 
              style="display:inline;"
              sec:authorize="hasAnyRole('ADMIN', 'GESTOR')">
            <button type="submit" class="btn btn-danger"
                    onclick="return confirm('Tem certeza que deseja deletar?')">
                Deletar
            </button>
        </form>
    </td>
</tr>
```

---

## 🧪 Como Testar as Permissões

### 1️⃣ Testar como FUNCIONÁRIO (não pode deletar):

```bash
# 1. Fazer login como funcionário
# Email: funcionario@example.com | Senha: password

# 2. Ir para lista de produtos
# URL: http://localhost:8080/products

# 3. Verificar:
✅ Botão "Editar" VISÍVEL
❌ Botão "Deletar" ESCONDIDO

# 4. Tentar acessar URL diretamente (hackear):
# POST http://localhost:8080/products/1/delete

# Resultado esperado:
❌ 403 Forbidden - Access Denied
```

### 2️⃣ Testar como GESTOR (pode deletar):

```bash
# 1. Fazer login como gestor
# Email: gestor@example.com | Senha: password

# 2. Ir para lista de produtos
# URL: http://localhost:8080/products

# 3. Verificar:
✅ Botão "Editar" VISÍVEL
✅ Botão "Deletar" VISÍVEL

# 4. Clicar em deletar
# Resultado esperado:
✅ Produto deletado com sucesso!
```

### 3️⃣ Testar como ADMIN (pode tudo):

```bash
# 1. Fazer login como admin
# Email: admin@example.com | Senha: password

# 2. Ir para lista de produtos
✅ Pode ver, criar, editar, deletar produtos

# 3. Ir para lista de usuários
# URL: http://localhost:8080/users
✅ Pode gerenciar usuários (só ADMIN tem acesso)
```

---

## 🎓 Comparação Visual - Laravel vs Spring Boot

| Conceito                | Laravel                        | Spring Boot                          |
|-------------------------|--------------------------------|--------------------------------------|
| **Proteção de Rota**    | `Route::middleware('role:admin')` | `.requestMatchers("/users/**").hasRole("ADMIN")` |
| **Proteção de Método**  | `$this->authorize('delete', $product)` | `@PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")` |
| **Proteção de View**    | `@can('delete', $product)`     | `sec:authorize="hasAnyRole('ADMIN', 'GESTOR')"` |
| **Definir Roles**       | `assignRole('admin')`          | `user.setRole(Role.ADMIN)`           |
| **Verificar Role**      | `$user->hasRole('admin')`      | `user.getRole() == Role.ADMIN`       |
| **Policy**              | `ProductPolicy::class`         | `@PreAuthorize` + `Role.canDeleteProducts()` |
| **Gate**                | `Gate::define('delete-product')` | `@PreAuthorize("hasRole('ADMIN')")` |

---

## 🔄 Fluxo Completo - Do Login ao Delete

```
┌─────────────────────────────────────────────────────────┐
│  1️⃣  USUÁRIO FAZ LOGIN                                   │
│     Email: gestor@example.com                           │
│     Senha: password                                     │
└────────────────────┬────────────────────────────────────┘
                     ↓
┌─────────────────────────────────────────────────────────┐
│  2️⃣  SPRING SECURITY VERIFICA NO BANCO                   │
│     UserService.loadUserByUsername()                    │
│     → Retorna User com Role.GESTOR                      │
└────────────────────┬────────────────────────────────────┘
                     ↓
┌─────────────────────────────────────────────────────────┐
│  3️⃣  SPRING CRIA AUTHENTICATION COM ROLES               │
│     Authentication.authorities = ["ROLE_GESTOR"]        │
│     SecurityContext.setAuthentication(auth)             │
└────────────────────┬────────────────────────────────────┘
                     ↓
┌─────────────────────────────────────────────────────────┐
│  4️⃣  USUÁRIO NAVEGA PARA /products                      │
│     SecurityConfig verifica:                            │
│     .requestMatchers("/products/**").authenticated()    │
│     ✅ GESTOR está autenticado → PERMITE                │
└────────────────────┬────────────────────────────────────┘
                     ↓
┌─────────────────────────────────────────────────────────┐
│  5️⃣  VIEW RENDERIZA COM sec:authorize                   │
│     <form sec:authorize="hasAnyRole('ADMIN','GESTOR')"> │
│     ✅ GESTOR tem role → MOSTRA BOTÃO DELETAR           │
└────────────────────┬────────────────────────────────────┘
                     ↓
┌─────────────────────────────────────────────────────────┐
│  6️⃣  USUÁRIO CLICA EM DELETAR                           │
│     POST /products/1/delete                             │
└────────────────────┬────────────────────────────────────┘
                     ↓
┌─────────────────────────────────────────────────────────┐
│  7️⃣  SECURITY CONFIG VERIFICA ROTA                      │
│     .requestMatchers("/products/*/delete")              │
│       .hasAnyRole("ADMIN", "GESTOR")                    │
│     ✅ GESTOR tem role → PERMITE                        │
└────────────────────┬────────────────────────────────────┘
                     ↓
┌─────────────────────────────────────────────────────────┐
│  8️⃣  CONTROLLER VERIFICA @PreAuthorize                  │
│     @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")      │
│     ✅ GESTOR tem role → EXECUTA MÉTODO                 │
└────────────────────┬────────────────────────────────────┘
                     ↓
┌─────────────────────────────────────────────────────────┐
│  9️⃣  PRODUTO É DELETADO                                 │
│     productService.delete(id)                           │
│     ✅ SUCESSO                                          │
└─────────────────────────────────────────────────────────┘
```

---

## 📝 Resumo - O que já está funcionando

### ✅ IMPLEMENTADO:

1. **Role Enum** (`Role.java`):
   - ✅ 3 perfis: ADMIN, GESTOR, FUNCIONARIO
   - ✅ Métodos de permissão: `canDeleteProducts()`, `canManageUsers()`

2. **User Model** (`User.java`):
   - ✅ Campo `role` usando `Role` enum
   - ✅ `getAuthorities()` retorna `ROLE_` + nome do enum

3. **SecurityConfig** (`SecurityConfig.java`):
   - ✅ `@EnableMethodSecurity` habilitado
   - ✅ Rotas protegidas por role:
     - `/users/**` → só ADMIN
     - `/products/*/delete` → ADMIN e GESTOR
     - `/products/**` → qualquer autenticado

4. **ProductController** (`ProductController.java`):
   - ✅ Método `delete()` com `@PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")`

### 🔄 PRÓXIMOS PASSOS:

1. **Atualizar Views** (products/index.html, products/show.html):
   - Adicionar `sec:authorize` para esconder botão deletar de FUNCIONARIO

2. **Criar UserController**:
   - CRUD de usuários (só ADMIN)
   - Atribuir roles aos usuários

3. **Criar Views de Usuários**:
   - users/index.html - Listar usuários
   - users/form.html - Criar/editar usuário com dropdown de roles

4. **Atualizar DatabaseSeeder**:
   - Criar usuário admin, gestor, funcionario para testes

5. **Criar Profile Page**:
   - Usuário ver próprio perfil e role
   - Editar nome/email/senha
   - Não pode mudar próprio role

---

## 🚀 Como Continuar

Quer que eu implemente a **CAMADA 3 (View)** agora? Vou:

1. ✏️ Atualizar `products/index.html` com `sec:authorize`
2. ✏️ Atualizar `products/show.html` com `sec:authorize`
3. 📦 Adicionar dependência do Thymeleaf Security no `pom.xml`
4. 🧪 Testar visualmente com cada role

**Me confirme para continuar!** 😊
