# 🔐 Sistema de Controle de Perfis e Permissões

> **GUIA DIDÁTICO PARA ENTENDER FACILMENTE** 📚  
> **Com comparações Laravel vs Spring Boot**

---

## 🎯 O QUE VAMOS CRIAR?

Um sistema onde diferentes tipos de usuários têm diferentes poderes no sistema.

**Pense assim:**
- 👑 **ADMIN** = Dono da empresa (pode TUDO)
- 👔 **GESTOR** = Gerente (pode quase tudo, menos mexer em usuários)
- 👤 **FUNCIONARIO** = Funcionário (pode trabalhar, mas não pode deletar)

---

## 📊 TABELA DE PERMISSÕES (O que cada um pode fazer?)

```
┌──────────────────────┬─────────┬──────────┬──────────────┐
│ O QUE FAZER?         │  ADMIN  │  GESTOR  │  FUNCIONARIO │
├──────────────────────┼─────────┼──────────┼──────────────┤
│ Ver produtos         │    ✅   │    ✅    │      ✅      │
│ Criar produtos       │    ✅   │    ✅    │      ✅      │
│ Editar produtos      │    ✅   │    ✅    │      ✅      │
│ Deletar produtos     │    ✅   │    ✅    │      ❌      │
│ Ver usuários         │    ✅   │    ❌    │      ❌      │
│ Criar usuários       │    ✅   │    ❌    │      ❌      │
│ Editar usuários      │    ✅   │    ❌    │      ❌      │
│ Deletar usuários     │    ✅   │    ❌    │      ❌      │
│ Mudar perfil (role)  │    ✅   │    ❌    │      ❌      │
└──────────────────────┴─────────┴──────────┴──────────────┘
```

---

## 🎓 COMPARAÇÃO: LARAVEL vs SPRING BOOT

### **NO LARAVEL (com Spatie Permission ou Sanctum):**

```php
// 1️⃣ Criar roles (perfis)
Role::create(['name' => 'admin']);
Role::create(['name' => 'gestor']);
Role::create(['name' => 'funcionario']);

// 2️⃣ Atribuir role a um usuário
$user->assignRole('admin');

// 3️⃣ Verificar se usuário tem role
if ($user->hasRole('admin')) {
    echo "Usuário é admin!";
}

// 4️⃣ Proteger rota por role
Route::middleware(['role:admin'])->group(function() {
    Route::get('/users', [UserController::class, 'index']);
});

// 5️⃣ Proteger função no controller
public function delete(Product $product) {
    // Verifica se pode deletar
    if (! $user->hasRole(['admin', 'gestor'])) {
        abort(403, 'Sem permissão');
    }
    
    $product->delete();
}

// 6️⃣ Proteger botão na view (Blade)
@can('delete-product')
    <button>Deletar</button>
@endcan

// Ou com role:
@role('admin')
    <a href="/users">Gerenciar Usuários</a>
@endrole
```

---

### **NO SPRING BOOT (Este Projeto):**

```java
// 1️⃣ Criar enum de roles (perfis)
public enum Role {
    ADMIN, GESTOR, FUNCIONARIO
}

// 2️⃣ Atribuir role a um usuário
user.setRole(Role.ADMIN);

// 3️⃣ Verificar se usuário tem role
if (user.getRole() == Role.ADMIN) {
    System.out.println("Usuário é admin!");
}

// 4️⃣ Proteger rota por role (SecurityConfig)
http.authorizeHttpRequests(auth -> auth
    .requestMatchers("/users/**").hasRole("ADMIN")
    .requestMatchers("/products/*/delete").hasAnyRole("ADMIN", "GESTOR")
);

// 5️⃣ Proteger função no controller com @PreAuthorize
@PreAuthorize("hasRole('ADMIN') or hasRole('GESTOR')")
@PostMapping("/{id}/delete")
public String delete(@PathVariable Long id) {
    productService.deleteById(id);
    return "redirect:/products";
}

// 6️⃣ Proteger botão na view (Thymeleaf)
<div sec:authorize="hasRole('ADMIN') or hasRole('GESTOR')">
    <button>Deletar</button>
</div>

<!-- Ou verificando role específica: -->
<div sec:authorize="hasRole('ADMIN')">
    <a href="/users">Gerenciar Usuários</a>
</div>
```

---

## 📁 ESTRUTURA DO SISTEMA

### **1. Role.java** (Enum de Perfis)

```
src/main/java/com/portfolio/crud/enums/Role.java
```

**O que faz?**
- Define os 3 perfis: ADMIN, GESTOR, FUNCIONARIO
- Tem métodos para verificar permissões
- Similar ao Spatie Permission do Laravel

**Exemplo:**
```java
Role.ADMIN.canDeleteProducts()    // true
Role.GESTOR.canDeleteProducts()   // true
Role.FUNCIONARIO.canDeleteProducts() // false

Role.ADMIN.canManageUsers()       // true
Role.GESTOR.canManageUsers()      // false
```

---

### **2. User.java** (Model de Usuário)

```
src/main/java/com/portfolio/crud/model/User.java
```

**O que foi modificado?**
- Adicionado campo `role` (tipo: Role enum)
- Perfil padrão: FUNCIONARIO
- Integração com Spring Security

**Antes:**
```java
public enum Role {
    USER, ADMIN  // Só tinha 2 perfis
}
```

**Depois:**
```java
// Importa enum externo
import com.portfolio.crud.enums.Role;

// Campo no banco
@Enumerated(EnumType.STRING)
@Column(nullable = false)
private Role role = Role.FUNCIONARIO;
```

---

### **3. SecurityConfig.java** (Configuração de Segurança)

```
src/main/java/com/portfolio/crud/config/SecurityConfig.java
```

**O que vamos adicionar?**
- Regras de acesso por perfil (role)
- Definir quem pode acessar qual rota

**Exemplo:**
```java
http.authorizeHttpRequests(auth -> auth
    // ADMIN pode gerenciar usuários
    .requestMatchers("/users/**").hasRole("ADMIN")
    
    // ADMIN e GESTOR podem deletar produtos
    .requestMatchers("/products/*/delete").hasAnyRole("ADMIN", "GESTOR")
    
    // Todos autenticados podem ver produtos
    .requestMatchers("/products").authenticated()
);
```

---

### **4. ProductController.java** (Controller de Produtos)

```
src/main/java/com/portfolio/crud/controller/ProductController.java
```

**O que vamos adicionar?**
- `@PreAuthorize` nos métodos de delete
- Verificação de permissão antes de deletar

**Exemplo:**
```java
@PreAuthorize("hasRole('ADMIN') or hasRole('GESTOR')")
@PostMapping("/{id}/delete")
public String delete(@PathVariable Long id, RedirectAttributes ra) {
    // Só ADMIN e GESTOR chegam aqui
    productService.deleteById(id);
    ra.addFlashAttribute("success", "Produto deletado!");
    return "redirect:/products";
}
```

---

### **5. Views (Thymeleaf) - Ocultar/Mostrar Botões**

```
src/main/resources/templates/products/index.html
src/main/resources/templates/products/show.html
```

**O que vamos fazer?**
- Mostrar botão DELETE só para ADMIN e GESTOR
- Mostrar link "Gerenciar Usuários" só para ADMIN

**Exemplo:**
```html
<!-- Botão DELETE (só ADMIN e GESTOR) -->
<div sec:authorize="hasRole('ADMIN') or hasRole('GESTOR')">
    <button type="button" data-bs-toggle="modal" data-bs-target="#deleteModal">
        <i class="bi bi-trash"></i> Deletar
    </button>
</div>

<!-- Link Usuários (só ADMIN) -->
<div sec:authorize="hasRole('ADMIN')">
    <a href="/users" class="nav-link">
        <i class="bi bi-people"></i> Gerenciar Usuários
    </a>
</div>
```

---

## 🔄 FLUXO COMPLETO (Passo a Passo)

### **1. Usuário faz LOGIN**

```
┌─────────────┐
│  Login      │
│  joao@...   │
│  senha123   │
└──────┬──────┘
       │
       ↓
┌─────────────────────────────┐
│ Spring Security valida      │
│ - Email existe?             │
│ - Senha correta?            │
│ - Busca usuário no banco    │
└──────┬──────────────────────┘
       │
       ↓
┌──────────────────────────────┐
│ User carregado do banco:     │
│ - id: 1                      │
│ - name: "João Silva"         │
│ - email: "joao@example.com"  │
│ - role: FUNCIONARIO          │
└──────┬───────────────────────┘
       │
       ↓
┌────────────────────────────────┐
│ Spring Security cria sessão    │
│ - Armazena user na sessão      │
│ - Adiciona authorities:        │
│   ["ROLE_FUNCIONARIO"]         │
└──────┬─────────────────────────┘
       │
       ↓
 ✅ LOGIN OK!
```

---

### **2. Usuário acessa PÁGINA DE PRODUTOS**

```
┌──────────────────────┐
│ GET /products        │
└──────┬───────────────┘
       │
       ↓
┌──────────────────────────────┐
│ SecurityConfig verifica:     │
│ - Usuário está logado? ✅    │
│ - /products permite? ✅      │
│ (qualquer autenticado pode)  │
└──────┬───────────────────────┘
       │
       ↓
┌────────────────────────────────┐
│ ProductController.index()      │
│ - Busca produtos no banco      │
│ - Passa para view              │
└──────┬─────────────────────────┘
       │
       ↓
┌──────────────────────────────────┐
│ products/index.html              │
│ - Mostra lista de produtos       │
│ - Verifica role para botões:     │
│                                  │
│ ✅ Botão VER (todos podem)       │
│ ✅ Botão EDITAR (todos podem)    │
│ ❓ Botão DELETE?                 │
│    - Se ADMIN ou GESTOR: ✅      │
│    - Se FUNCIONARIO: ❌ (oculto) │
└──────────────────────────────────┘
```

---

### **3. FUNCIONÁRIO tenta DELETAR um produto**

**Cenário 1: Via URL direto (tentando burlar)**

```
┌──────────────────────────┐
│ POST /products/5/delete  │
│ (FUNCIONARIO digitou URL)│
└──────┬───────────────────┘
       │
       ↓
┌──────────────────────────────────┐
│ SecurityConfig verifica:         │
│ - Rota: /products/*/delete       │
│ - Requer: ADMIN ou GESTOR        │
│ - Usuário tem: FUNCIONARIO       │
│ - RESULTADO: ❌ BLOQUEADO!       │
└──────┬───────────────────────────┘
       │
       ↓
┌────────────────────────────┐
│ 🚫 ERRO 403 FORBIDDEN      │
│ "Acesso negado!"           │
└────────────────────────────┘
```

**Cenário 2: Botão nem aparece na tela**

```
┌─────────────────────────────────┐
│ products/index.html             │
│                                 │
│ <div sec:authorize=             │
│   "hasRole('ADMIN') or          │
│    hasRole('GESTOR')">          │
│   <button>DELETE</button>       │
│ </div>                          │
│                                 │
│ ↓ Thymeleaf verifica role       │
│                                 │
│ FUNCIONARIO NÃO tem?            │
│ ❌ DIV é REMOVIDA do HTML!      │
│ (nem aparece no navegador)      │
└─────────────────────────────────┘
```

---

### **4. GESTOR deleta um produto (SUCESSO)**

```
┌──────────────────────────┐
│ 1. GESTOR clica DELETE   │
└──────┬───────────────────┘
       │
       ↓
┌──────────────────────────────┐
│ 2. Modal de confirmação      │
│    "Tem certeza?"            │
│    [Cancelar] [Sim, Deletar] │
└──────┬───────────────────────┘
       │
       ↓
┌──────────────────────────────┐
│ 3. POST /products/5/delete   │
└──────┬───────────────────────┘
       │
       ↓
┌──────────────────────────────────────┐
│ 4. SecurityConfig verifica:          │
│    - Rota requer: ADMIN ou GESTOR    │
│    - Usuário tem: GESTOR             │
│    - ✅ PERMITIDO!                   │
└──────┬───────────────────────────────┘
       │
       ↓
┌──────────────────────────────────────┐
│ 5. @PreAuthorize no controller:      │
│    hasRole('ADMIN') or               │
│    hasRole('GESTOR')                 │
│    - ✅ GESTOR passa na verificação! │
└──────┬───────────────────────────────┘
       │
       ↓
┌──────────────────────────────────┐
│ 6. productService.deleteById(5)  │
│    - Deleta do banco             │
│    - Deleta imagem do disco      │
└──────┬───────────────────────────┘
       │
       ↓
┌────────────────────────────────┐
│ 7. Redirect para /products     │
│    + FlashMessage:             │
│    "✅ Produto deletado!"      │
└────────────────────────────────┘
```

---

## 🎨 EXEMPLOS VISUAIS DAS TELAS

### **📱 TELA para FUNCIONARIO:**

```
┌─────────────────────────────────────────┐
│  📦 Produtos                            │
├─────────────────────────────────────────┤
│  [➕ Novo Produto]                      │
│                                         │
│  ┌────────────────────────────────────┐│
│  │ 📱 Smartphone Samsung              ││
│  │ R$ 2.999,99                        ││
│  │ [👁️ Ver] [✏️ Editar]               ││
│  │ ❌ Botão DELETE não aparece!       ││
│  └────────────────────────────────────┘│
│                                         │
│  ┌────────────────────────────────────┐│
│  │ 💻 Notebook Dell                   ││
│  │ R$ 3.499,99                        ││
│  │ [👁️ Ver] [✏️ Editar]               ││
│  │ ❌ Botão DELETE não aparece!       ││
│  └────────────────────────────────────┘│
└─────────────────────────────────────────┘
```

---

### **📱 TELA para GESTOR:**

```
┌─────────────────────────────────────────┐
│  📦 Produtos                            │
├─────────────────────────────────────────┤
│  [➕ Novo Produto]                      │
│                                         │
│  ┌────────────────────────────────────┐│
│  │ 📱 Smartphone Samsung              ││
│  │ R$ 2.999,99                        ││
│  │ [👁️ Ver] [✏️ Editar] [🗑️ Deletar] ││
│  │ ✅ Botão DELETE aparece!           ││
│  └────────────────────────────────────┘│
│                                         │
│  ┌────────────────────────────────────┐│
│  │ 💻 Notebook Dell                   ││
│  │ R$ 3.499,99                        ││
│  │ [👁️ Ver] [✏️ Editar] [🗑️ Deletar] ││
│  │ ✅ Botão DELETE aparece!           ││
│  └────────────────────────────────────┘│
└─────────────────────────────────────────┘
```

---

### **📱 TELA para ADMIN:**

```
┌─────────────────────────────────────────┐
│  Menu Superior:                         │
│  [📦 Produtos] [👥 Usuários] [⚙️ Config]│
│            ↑                            │
│  ✅ Link "Usuários" SÓ para ADMIN!     │
├─────────────────────────────────────────┤
│  📦 Produtos                            │
├─────────────────────────────────────────┤
│  [➕ Novo Produto]                      │
│                                         │
│  ┌────────────────────────────────────┐│
│  │ 📱 Smartphone Samsung              ││
│  │ R$ 2.999,99                        ││
│  │ [👁️ Ver] [✏️ Editar] [🗑️ Deletar] ││
│  │ ✅ Botão DELETE aparece!           ││
│  └────────────────────────────────────┘│
│                                         │
│  ┌────────────────────────────────────┐│
│  │ 💻 Notebook Dell                   ││
│  │ R$ 3.499,99                        ││
│  │ [👁️ Ver] [✏️ Editar] [🗑️ Deletar] ││
│  │ ✅ Botão DELETE aparece!           ││
│  └────────────────────────────────────┘│
└─────────────────────────────────────────┘
```

---

## 🛡️ CAMADAS DE PROTEÇÃO

O sistema tem **3 camadas de segurança**:

```
┌─────────────────────────────────────────────┐
│ 1️⃣ CAMADA VIEW (Thymeleaf)                 │
│ ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━ │
│ - Botão nem aparece se não tiver permissão │
│ - Usa: sec:authorize="hasRole('...')"      │
│ - Mais amigável para o usuário             │
└─────────────────────────────────────────────┘
           │
           ↓
┌─────────────────────────────────────────────┐
│ 2️⃣ CAMADA ROTA (SecurityConfig)            │
│ ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━ │
│ - Bloqueia acesso direto por URL           │
│ - Retorna 403 Forbidden                    │
│ - Usa: .hasRole() ou .hasAnyRole()         │
│ - Protege contra tentativa de burlar       │
└─────────────────────────────────────────────┘
           │
           ↓
┌─────────────────────────────────────────────┐
│ 3️⃣ CAMADA CONTROLLER (@PreAuthorize)       │
│ ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━ │
│ - Verificação final antes de executar      │
│ - Mais flexível (pode combinar condições)  │
│ - Usa: @PreAuthorize("hasRole('...')")     │
│ - Última linha de defesa                   │
└─────────────────────────────────────────────┘
```

**Por que 3 camadas?**

1. **VIEW:** Melhor UX (não mostra botão inútil)
2. **ROTA:** Impede acesso direto por URL
3. **CONTROLLER:** Garante 100% que código sensível não execute

---

## 📝 PRÓXIMOS PASSOS

Agora vou implementar:

1. ✅ **Atualizar SecurityConfig** - Regras de acesso por role
2. ✅ **Atualizar ProductController** - Adicionar @PreAuthorize
3. ✅ **Atualizar Views** - Mostrar/ocultar botões
4. ✅ **Criar UserController** - Gerenciamento de usuários (só ADMIN)
5. ✅ **Criar Views de Usuários** - CRUD de usuários
6. ✅ **Atualizar Seeder** - Criar usuários de teste de cada perfil
7. ✅ **Criar tela de perfil** - Usuário ver seu próprio perfil

---

**🎉 Vamos implementar tudo isso agora!**

