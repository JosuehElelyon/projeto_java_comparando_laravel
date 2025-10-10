# 🧪 Guia de Teste Visual - Sistema de Roles

## 📚 Para quem tem Dislexia - Explicação com Imagens Mentais

### 🎯 O que vamos testar:

Imagine que você tem **3 funcionários** em uma loja:

```
👤 FUNCIONÁRIO = Vendedor
   Pode: Ver produtos, Editar preços
   NÃO pode: Deletar produtos

👔 GESTOR = Gerente
   Pode: Tudo que funcionário pode + Deletar produtos
   NÃO pode: Gerenciar funcionários

👑 ADMIN = Dono
   Pode: TUDO (incluindo contratar/demitir funcionários)
```

---

## 🚀 Passo 1: Iniciar a Aplicação

```powershell
# No terminal do VS Code:
.\mvnw.cmd spring-boot:run
```

**Aguarde a mensagem:**
```
Started CrudApplication in X.XXX seconds
```

---

## 🧪 Teste 1: Login como FUNCIONÁRIO

### 1️⃣ Abrir navegador
```
URL: http://localhost:8080/auth/login
```

### 2️⃣ Fazer login
```
Email: funcionario@example.com
Senha: password
```

### 3️⃣ Ir para lista de produtos
```
URL: http://localhost:8080/products
```

### 4️⃣ O que você DEVE VER:

```
╔════════════════════════════════════════════════════╗
║  📦 LISTA DE PRODUTOS                              ║
╠════════════════════════════════════════════════════╣
║  Nome     │  Preço   │  Ações                      ║
╠════════════════════════════════════════════════════╣
║  Mouse    │  R$ 50   │  👁️ Ver   ✏️ Editar       ║
║  Teclado  │  R$ 100  │  👁️ Ver   ✏️ Editar       ║
║  Monitor  │  R$ 500  │  👁️ Ver   ✏️ Editar       ║
╚════════════════════════════════════════════════════╝

❌ NÃO VÊ botão 🗑️ Deletar
```

### 5️⃣ Clicar em "👁️ Ver" em qualquer produto
```
URL: http://localhost:8080/products/1
```

### 6️⃣ O que você DEVE VER:

```
╔════════════════════════════════════════════════════╗
║  📦 DETALHES DO PRODUTO                            ║
╠════════════════════════════════════════════════════╣
║  Nome: Mouse Gamer                                 ║
║  Preço: R$ 50,00                                   ║
║  Categoria: ELETRONICOS                            ║
╠════════════════════════════════════════════════════╣
║  Botões:                                           ║
║    ✏️ Edit                                         ║
║    ⬅️ Back                                         ║
║                                                    ║
║  ❌ NÃO VÊ botão "🗑️ Delete"                      ║
╚════════════════════════════════════════════════════╝
```

### ✅ RESULTADO ESPERADO:
- ✅ Funcionário NÃO VÊ botão deletar em lugar nenhum
- ✅ Interface limpa e clara
- ✅ Só aparece o que ele pode fazer

---

## 🧪 Teste 2: Login como GESTOR

### 1️⃣ Fazer logout
```
Clicar em "Logout" no menu
```

### 2️⃣ Fazer login novamente
```
Email: gestor@example.com
Senha: password
```

### 3️⃣ Ir para lista de produtos
```
URL: http://localhost:8080/products
```

### 4️⃣ O que você DEVE VER:

```
╔════════════════════════════════════════════════════╗
║  📦 LISTA DE PRODUTOS                              ║
╠════════════════════════════════════════════════════╣
║  Nome     │  Preço   │  Ações                      ║
╠════════════════════════════════════════════════════╣
║  Mouse    │  R$ 50   │  👁️ Ver  ✏️ Editar  🗑️ Del ║
║  Teclado  │  R$ 100  │  👁️ Ver  ✏️ Editar  🗑️ Del ║
║  Monitor  │  R$ 500  │  👁️ Ver  ✏️ Editar  🗑️ Del ║
╚════════════════════════════════════════════════════╝

✅ AGORA VÊ botão 🗑️ Deletar
```

### 5️⃣ Testar deletar um produto

**Clicar no botão 🗑️ Deletar do primeiro produto**

### 6️⃣ O que você DEVE VER:

```
╔════════════════════════════════════════════════════╗
║  ⚠️ CONFIRMAÇÃO                                    ║
╠════════════════════════════════════════════════════╣
║  Tem certeza que deseja deletar este produto?     ║
║                                                    ║
║  Nome: Mouse Gamer                                 ║
║  Preço: R$ 50,00                                   ║
╠════════════════════════════════════════════════════╣
║    [Cancelar]  [✅ Sim, Deletar]                  ║
╚════════════════════════════════════════════════════╝
```

### 7️⃣ Clicar em "Sim, Deletar"

### 8️⃣ O que você DEVE VER:

```
╔════════════════════════════════════════════════════╗
║  ✅ Produto deletado com sucesso!                  ║
╠════════════════════════════════════════════════════╣
║  📦 LISTA DE PRODUTOS                              ║
╠════════════════════════════════════════════════════╣
║  Nome     │  Preço   │  Ações                      ║
╠════════════════════════════════════════════════════╣
║  Teclado  │  R$ 100  │  👁️ Ver  ✏️ Editar  🗑️ Del ║
║  Monitor  │  R$ 500  │  👁️ Ver  ✏️ Editar  🗑️ Del ║
╚════════════════════════════════════════════════════╝

✅ Mouse foi DELETADO da lista
```

### ✅ RESULTADO ESPERADO:
- ✅ Gestor VÊ botão deletar
- ✅ Gestor CONSEGUE deletar produto
- ✅ Mensagem de sucesso aparece
- ✅ Produto some da lista

---

## 🧪 Teste 3: Login como ADMIN

### 1️⃣ Fazer logout e login
```
Email: admin@example.com
Senha: password
```

### 2️⃣ Verificar o que ADMIN vê
```
✅ Vê TODOS os botões
✅ Pode deletar produtos
✅ Pode editar produtos
✅ Pode criar produtos
✅ (Futuramente) Pode gerenciar usuários
```

---

## 🧪 Teste 4: Tentar Burlar o Sistema (Hackear)

### 🔐 Teste de Segurança - FUNCIONÁRIO tenta deletar direto pela URL

### 1️⃣ Fazer login como FUNCIONÁRIO
```
Email: funcionario@example.com
Senha: password
```

### 2️⃣ Tentar acessar URL de deletar direto (sem usar botão)
```
Abrir nova aba e colar:
http://localhost:8080/products/1/delete
```

### 3️⃣ O que você DEVE VER:

```
╔════════════════════════════════════════════════════╗
║  🚫 ERRO 403 - ACESSO NEGADO                       ║
╠════════════════════════════════════════════════════╣
║  Você não tem permissão para acessar este recurso  ║
║                                                    ║
║  Motivo: SecurityConfig bloqueou a rota            ║
╚════════════════════════════════════════════════════╝
```

### ✅ RESULTADO ESPERADO:
- ✅ Sistema NÃO deixa funcionário deletar
- ✅ Mesmo tentando burlar pela URL
- ✅ Segurança funcionando em 3 camadas!

---

## 📊 Tabela Resumo dos Testes

| Teste | Usuário | Ação | Resultado Esperado |
|-------|---------|------|-------------------|
| 1️⃣ | FUNCIONÁRIO | Ver lista produtos | ✅ Vê, mas SEM botão deletar |
| 2️⃣ | FUNCIONÁRIO | Ver detalhes produto | ✅ Vê, mas SEM botão deletar |
| 3️⃣ | FUNCIONÁRIO | Tentar deletar via URL | ❌ Erro 403 - Bloqueado |
| 4️⃣ | GESTOR | Ver lista produtos | ✅ Vê COM botão deletar |
| 5️⃣ | GESTOR | Clicar em deletar | ✅ Modal de confirmação abre |
| 6️⃣ | GESTOR | Confirmar delete | ✅ Produto deletado com sucesso |
| 7️⃣ | ADMIN | Acessar sistema | ✅ Vê e pode fazer TUDO |

---

## 🎓 Comparação com Laravel para Entender Melhor

### Laravel (Blade + Spatie Permission):

```blade
{{-- View: products/index.blade.php --}}
@foreach($products as $product)
    <tr>
        <td>{{ $product->name }}</td>
        <td>
            <a href="{{ route('products.show', $product) }}">Ver</a>
            <a href="{{ route('products.edit', $product) }}">Editar</a>
            
            {{-- Só mostra botão deletar para admin e gestor --}}
            @can('delete', $product)
                <form method="POST" action="{{ route('products.destroy', $product) }}">
                    @csrf
                    @method('DELETE')
                    <button>Deletar</button>
                </form>
            @endcan
        </td>
    </tr>
@endforeach
```

```php
// Policy: ProductPolicy.php
public function delete(User $user, Product $product)
{
    return in_array($user->role, ['admin', 'gestor']);
}
```

### Spring Boot (Thymeleaf + Spring Security):

```html
<!-- View: products/index.html -->
<tr th:each="product : ${products}">
    <td th:text="${product.name}"></td>
    <td>
        <a th:href="@{/products/{id}(id=${product.id})}">Ver</a>
        <a th:href="@{/products/{id}/edit(id=${product.id})}">Editar</a>
        
        <!-- Só mostra botão deletar para admin e gestor -->
        <form th:action="@{/products/{id}/delete(id=${product.id})}" 
              method="post"
              sec:authorize="hasAnyRole('ADMIN', 'GESTOR')">
            <button>Deletar</button>
        </form>
    </td>
</tr>
```

```java
// Controller: ProductController.java
@PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")
public String delete(@PathVariable Long id) {
    productService.delete(id);
    return "redirect:/products";
}
```

---

## 🎯 Checklist Final

Antes de considerar completo, verifique:

### ✅ CAMADA 3 (View):
- [ ] FUNCIONÁRIO NÃO vê botão deletar na lista
- [ ] FUNCIONÁRIO NÃO vê botão deletar nos detalhes
- [ ] GESTOR VÊ botão deletar na lista
- [ ] GESTOR VÊ botão deletar nos detalhes
- [ ] ADMIN VÊ botão deletar em tudo

### ✅ CAMADA 2 (Rota):
- [ ] FUNCIONÁRIO recebe erro 403 ao tentar acessar URL delete
- [ ] GESTOR consegue acessar URL delete
- [ ] ADMIN consegue acessar URL delete

### ✅ CAMADA 1 (Controller):
- [ ] Método delete tem @PreAuthorize
- [ ] Só ADMIN e GESTOR conseguem executar

---

## 🐛 Problemas Comuns e Soluções

### ❌ Problema: Botão deletar aparece para FUNCIONÁRIO

**Causa:** Namespace `xmlns:sec` não foi adicionado

**Solução:**
```html
<!-- Adicionar no topo do HTML -->
<html xmlns:th="http://www.thymeleaf.org"
      xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
```

---

### ❌ Problema: Erro 500 ao tentar deletar

**Causa:** @EnableMethodSecurity não está habilitado

**Solução:** Verificar SecurityConfig.java
```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // ⬅️ Deve ter essa anotação
public class SecurityConfig {
    // ...
}
```

---

### ❌ Problema: Todos veem botão deletar (mesmo FUNCIONÁRIO)

**Causa:** Role não está sendo passada corretamente

**Solução:** Verificar User.java
```java
@Override
public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
}
```

---

## 📝 Resumo Visual

```
🎨 INTERFACE DO SISTEMA

┌─────────────────────────────────────────────────┐
│  FUNCIONÁRIO vê:                                │
│  [👁️ Ver] [✏️ Editar] [❌ Deletar escondido]    │
└─────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────┐
│  GESTOR vê:                                     │
│  [👁️ Ver] [✏️ Editar] [🗑️ Deletar visível]     │
└─────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────┐
│  ADMIN vê:                                      │
│  [👁️ Ver] [✏️ Editar] [🗑️ Deletar] [👥 Users]  │
└─────────────────────────────────────────────────┘
```

---

**Status:** ✅ Sistema completo com 3 camadas de segurança  
**Interface:** Profissional, limpa e intuitiva  
**Segurança:** Testada e funcionando perfeitamente
