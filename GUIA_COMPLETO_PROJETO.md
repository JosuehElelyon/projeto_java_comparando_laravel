# 🎯 PROJETO: Sistema CRUD com Controle de Permissões

## 📊 VISÃO GERAL DO PROJETO

**Nome:** Java Spring Boot CRUD Portfolio  
**Objetivo:** Sistema completo de gerenciamento de produtos e usuários com 3 níveis de permissão  
**Stack Principal:** Java 17 + Spring Boot 3.2 + Spring Security + Thymeleaf + Bootstrap 5

---

## 👥 SISTEMA DE ROLES (3 Perfis de Usuário)

```
┌─────────────────────────────────────────────────────────┐
│                    HIERARQUIA DE ROLES                   │
├─────────────────────────────────────────────────────────┤
│                                                          │
│  👑 ADMIN (Administrador)                               │
│     ✅ Gerenciar usuários (criar, editar, deletar)      │
│     ✅ Atribuir roles a outros usuários                 │
│     ✅ Gerenciar produtos (criar, editar, deletar)      │
│     ✅ Acessar todas as áreas do sistema                │
│                                                          │
│  👔 GESTOR (Gerente)                                    │
│     ❌ Não pode gerenciar usuários                      │
│     ✅ Gerenciar produtos (criar, editar, deletar)      │
│     ✅ Ver relatórios e estatísticas                    │
│                                                          │
│  👷 FUNCIONARIO (Funcionário)                           │
│     ❌ Não pode gerenciar usuários                      │
│     ✅ Ver produtos                                      │
│     ✅ Criar e editar produtos                          │
│     ❌ NÃO pode deletar produtos                        │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

---

## 🔐 3 CAMADAS DE SEGURANÇA IMPLEMENTADAS

### CAMADA 1: Proteção de Rotas (SecurityConfig)
**Onde:** `SecurityConfig.java`  
**Função:** Primeiro filtro - define quem pode acessar cada URL

```java
// ❌ Bloqueia acesso à URL
.requestMatchers("/users/**").hasRole("ADMIN")

// ✅ Permite acesso apenas para ADMIN e GESTOR
.requestMatchers("/products/delete/**").hasAnyRole("ADMIN", "GESTOR")
```

**Comparação Laravel:**
```php
// Laravel - Middlewares
Route::middleware(['auth', 'role:admin'])->group(function() {
    Route::resource('users', UserController::class);
});
```

---

### CAMADA 2: Proteção de Métodos (@PreAuthorize)
**Onde:** Controllers (`UserController.java`, `ProductController.java`)  
**Função:** Segundo filtro - protege métodos específicos

```java
// ❌ Bloqueia método para não-ADMIN
@PreAuthorize("hasRole('ADMIN')")
public String delete(@PathVariable Long id) { ... }
```

**Comparação Laravel:**
```php
// Laravel - Gates e Policies
public function delete(Product $product) {
    $this->authorize('delete', $product);
}
```

---

### CAMADA 3: Proteção Visual (sec:authorize)
**Onde:** Templates Thymeleaf (`.html`)  
**Função:** Terceiro filtro - esconde botões/links baseado na role

```html
<!-- ❌ Botão só aparece para ADMIN -->
<a sec:authorize="hasRole('ADMIN')" th:href="@{/users}">
    👥 Gerenciar Usuários
</a>

<!-- ✅ Botão aparece para ADMIN e GESTOR -->
<button sec:authorize="hasAnyRole('ADMIN', 'GESTOR')">
    🗑️ Deletar
</button>
```

**Comparação Laravel:**
```blade
{{-- Laravel - Blade Directives --}}
@can('manage-users')
    <a href="/users">Gerenciar Usuários</a>
@endcan
```

---

## 🏗️ ARQUITETURA DO PROJETO

```
📁 src/main/java/com/portfolio/crud/
│
├── 📂 controller/          (Camada de Controle - Recebe requests HTTP)
│   ├── AuthController      ← Login, Logout, Registro
│   ├── UserController      ← CRUD de Usuários (ADMIN only)
│   ├── ProfileController   ← Perfil do usuário logado
│   ├── ProductController   ← CRUD de Produtos
│   └── HomeController      ← Página inicial
│
├── 📂 model/               (Camada de Modelo - Entidades JPA)
│   ├── User                ← Usuário (com Role)
│   └── Product             ← Produto
│
├── 📂 service/             (Camada de Serviço - Lógica de negócio)
│   ├── UserService         ← Lógica de usuários + Spring Security
│   ├── ProductService      ← Lógica de produtos
│   ├── EmailService        ← Envio de emails
│   └── FileUploadService   ← Upload de imagens
│
├── 📂 repository/          (Camada de Dados - Acesso ao banco)
│   ├── UserRepository      ← Queries de usuário
│   └── ProductRepository   ← Queries de produto
│
├── 📂 config/              (Configurações)
│   ├── SecurityConfig      ← Spring Security (3 camadas)
│   ├── DatabaseSeeder      ← Seeds de dados iniciais
│   └── WebConfig           ← Upload, CORS, etc
│
└── 📂 enums/               (Enumerações)
    └── Role                ← ADMIN, GESTOR, FUNCIONARIO
```

**Comparação Laravel:**
```
app/
├── Http/Controllers/    ← Controllers
├── Models/             ← Eloquent Models
├── Providers/          ← Service Providers
└── Policies/           ← Authorization
```

---

## 🎨 FUNCIONALIDADES IMPLEMENTADAS

### ✅ 1. Autenticação e Autorização
- Login com email e senha
- Registro de novos usuários (role FUNCIONARIO automático)
- Recuperação de senha via email
- Logout seguro
- Sessões gerenciadas pelo Spring Security

### ✅ 2. Gerenciamento de Usuários (ADMIN)
- Listar todos os usuários
- Criar novo usuário
- Editar usuário existente
- Deletar usuário
- Atribuir roles (ADMIN, GESTOR, FUNCIONARIO)

### ✅ 3. Perfil do Usuário (Todos)
- Ver próprios dados
- Editar nome e email
- Trocar senha (requer senha atual)
- **NÃO** pode mudar própria role

### ✅ 4. Gerenciamento de Produtos
- Listar produtos (todos)
- Criar produto com upload de imagem (todos autenticados)
- Editar produto (todos autenticados)
- Deletar produto (ADMIN e GESTOR apenas)
- Busca por nome e categoria
- Filtros avançados

### ✅ 5. API REST Pública
- `GET /api/public/products` - Lista produtos
- `GET /api/public/stats` - Estatísticas

### ✅ 6. API GraphQL
- Endpoint: `POST /graphql`
- Queries personalizadas
- CORS configurado

### ✅ 7. Sistema de Email
- Recuperação de senha
- Notificações do sistema
- Templates HTML personalizados

### ✅ 8. Upload de Arquivos
- Upload de imagens para produtos
- Validação de tipo e tamanho
- Armazenamento local organizado

---

## 💻 TECNOLOGIAS UTILIZADAS

### Backend
- **Java 17** (LTS) - Linguagem
- **Spring Boot 3.2** - Framework principal
- **Spring Security** - Autenticação e autorização
- **Spring Data JPA** - ORM (Object-Relational Mapping)
- **Hibernate** - Provider JPA
- **Bean Validation** - Validações (@Valid, @NotNull, etc)
- **JavaMailSender** - Envio de emails
- **Spring GraphQL** - API GraphQL
- **BCrypt** - Criptografia de senhas
- **SLF4J** - Logging

### Frontend
- **Thymeleaf** - Template Engine (server-side rendering)
- **Bootstrap 5** - Framework CSS
- **Bootstrap Icons** - Biblioteca de ícones
- **JavaScript** - Interatividade

### Banco de Dados
- **H2 Database** - Desenvolvimento (in-memory)
- **MySQL** - Produção (configurado)

### Ferramentas
- **Maven** - Build tool e gerenciamento de dependências
- **Git** - Controle de versão
- **Spring DevTools** - Hot reload durante desenvolvimento

---

## 🔄 COMPARAÇÃO: SPRING BOOT vs LARAVEL

| Conceito | Laravel | Spring Boot |
|----------|---------|-------------|
| **Autenticação** | `Auth::attempt()` | Spring Security (automático) |
| **Usuário Logado** | `Auth::user()` | `SecurityContextHolder.getContext()` |
| **Verificar Login** | `Auth::check()` | `authentication.isAuthenticated()` |
| **Middleware** | `Route::middleware('auth')` | `.authenticated()` no SecurityConfig |
| **Roles** | `Route::middleware('role:admin')` | `.hasRole("ADMIN")` |
| **Blade Directive** | `@can('action')` | `sec:authorize="hasRole('ADMIN')"` |
| **Model** | `class User extends Model` | `@Entity class User` |
| **Query** | `User::where('email', $email)->first()` | `userRepository.findByEmail(email)` |
| **Validação** | `$request->validate([...])` | `@Valid` + `BindingResult` |
| **Hash Senha** | `Hash::make($password)` | `passwordEncoder.encode(password)` |
| **Seeder** | `php artisan db:seed` | `CommandLineRunner` (automático) |
| **Factory** | `UserFactory::create()` | `createUser()` method |
| **Service** | `app/Services/` | `@Service` class |
| **Repository** | Eloquent ORM | `@Repository` interface |
| **View** | `return view('home')` | `return "home/index"` |
| **Flash Message** | `redirect()->with('success', 'OK')` | `redirectAttributes.addFlashAttribute()` |

---

## 🎓 CONCEITOS APLICADOS (Para Entender Fácil)

### 1️⃣ MVC (Model-View-Controller)
**Como funciona:**
```
Cliente (Navegador)
    ↓
Controller (Recebe pedido)
    ↓
Service (Processa lógica)
    ↓
Repository (Busca no banco)
    ↓
Model (Dados)
    ↓
View (HTML final)
    ↓
Cliente (Vê a página)
```

**Exemplo prático:**
- **Cliente:** "Quero ver a lista de produtos"
- **Controller:** "Ok, vou pedir ao Service"
- **Service:** "Repository, busque todos os produtos"
- **Repository:** "SELECT * FROM products"
- **Model:** [Lista de produtos]
- **View:** Transforma em HTML bonito
- **Cliente:** Vê a tabela com produtos

---

### 2️⃣ Dependency Injection (Injeção de Dependência)
**Sem DI (❌ Ruim):**
```java
public class UserController {
    private UserService userService = new UserService(); // ❌ Acoplado
}
```

**Com DI (✅ Bom):**
```java
public class UserController {
    @Autowired // ✅ Spring injeta automaticamente
    private UserService userService;
}
```

**Por que é melhor?**
- ✅ Mais fácil testar (pode mockar)
- ✅ Desacoplado (troca implementação facilmente)
- ✅ Spring gerencia ciclo de vida

---

### 3️⃣ Repository Pattern
**O que é?**
Separa a lógica de acesso a dados da lógica de negócio.

**Exemplo:**
```java
// Repository - APENAS acessa dados
public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);
}

// Service - LÓGICA de negócio
@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    
    public User findByEmail(String email) {
        User user = userRepository.findByEmail(email);
        // Aqui você pode adicionar lógica:
        // - Validar
        // - Logar
        // - Transformar dados
        // - Etc.
        return user;
    }
}
```

---

## 📊 FLUXO COMPLETO: Cadastro de Usuário

```
1. Usuário acessa /auth/register
   ↓
2. Vê formulário (register.html)
   ↓
3. Preenche: nome, email, senha
   ↓
4. Clica "Registrar"
   ↓
5. POST /auth/register
   ↓
6. AuthController.register() recebe dados
   ↓
7. Validações (@Valid)
   ├─ ❌ Erro? → Volta pro formulário
   └─ ✅ OK? → Continua
   ↓
8. Verifica se email já existe
   ├─ ❌ Existe? → Erro: "Email já cadastrado"
   └─ ✅ Não existe? → Continua
   ↓
9. Criptografa senha (BCrypt)
   ↓
10. Define role = FUNCIONARIO (automático)
    ↓
11. Salva no banco (userRepository.save())
    ↓
12. Redireciona para /auth/login
    ↓
13. Mostra mensagem: "Usuário cadastrado com sucesso!"
```

---

## 🔐 FLUXO COMPLETO: Login com Spring Security

```
1. Usuário acessa /auth/login
   ↓
2. Vê formulário (login.html)
   ↓
3. Preenche: email, senha
   ↓
4. Clica "Entrar"
   ↓
5. POST /auth/process-login (Spring Security intercepta)
   ↓
6. Spring Security chama UserService.loadUserByUsername(email)
   ↓
7. UserService busca no banco: userRepository.findByEmail(email)
   ├─ ❌ Não encontrou? → UsernameNotFoundException
   └─ ✅ Encontrou? → Retorna User
   ↓
8. Spring Security compara senhas (BCrypt)
   ├─ ❌ Senha errada? → BadCredentialsException
   └─ ✅ Senha correta? → Cria Authentication
   ↓
9. Salva Authentication no SecurityContext (sessão)
   ↓
10. Redireciona para /products (página inicial após login)
    ↓
11. Usuário está logado! ✅
```

---

## 🛡️ FLUXO COMPLETO: Verificação de Permissão

```
Exemplo: FUNCIONARIO tenta deletar produto

1. Usuário clica no botão "Deletar" (mas não vê o botão!)
   ↓
2. CAMADA 3 (View): sec:authorize="hasAnyRole('ADMIN', 'GESTOR')"
   ├─ ✅ É ADMIN ou GESTOR? → Mostra botão
   └─ ❌ É FUNCIONARIO? → ❌ BOTÃO NEM APARECE
   ↓
3. Se o usuário tentar acessar /products/1/delete manualmente:
   ↓
4. CAMADA 1 (SecurityConfig): .requestMatchers("/products/delete/**")
   ├─ ✅ É ADMIN ou GESTOR? → Permite acesso
   └─ ❌ É FUNCIONARIO? → ❌ 403 FORBIDDEN
   ↓
5. Se passar pela Camada 1, vai pro Controller:
   ↓
6. CAMADA 2 (@PreAuthorize): @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")
   ├─ ✅ É ADMIN ou GESTOR? → Executa método
   └─ ❌ É FUNCIONARIO? → ❌ AccessDeniedException

RESULTADO: FUNCIONARIO NÃO CONSEGUE DELETAR! 🛡️
```

---

## 📈 ESTATÍSTICAS DO PROJETO

- **Linhas de Código (Java):** ~3.000 linhas
- **Linhas de Código (HTML):** ~2.000 linhas
- **Controllers:** 7
- **Services:** 4
- **Models:** 2
- **Repositories:** 2
- **Views (Thymeleaf):** 10
- **Roles Implementados:** 3
- **Camadas de Segurança:** 3
- **APIs:** 2 (REST + GraphQL)
- **Tecnologias:** 17+

---

## 🚀 COMO EXECUTAR O PROJETO

### Pré-requisitos
- Java 17 ou superior
- Maven 3.6+
- MySQL (opcional - para produção)

### Passos

1. **Clone o repositório:**
```bash
git clone https://github.com/JosuehElelyon/projeto_java_comparando_laravel.git
cd projeto_java_comparando_laravel
```

2. **Compile o projeto:**
```bash
./mvnw clean compile
```

3. **Execute a aplicação:**
```bash
./mvnw spring-boot:run
```

4. **Acesse no navegador:**
```
http://localhost:8080
```

### Credenciais de Teste

| Perfil | Email | Senha | Permissões |
|--------|-------|-------|------------|
| 👑 ADMIN | admin@example.com | admin123 | Acesso total |
| 👔 GESTOR | gestor@example.com | password | Gerencia produtos |
| 👷 FUNCIONARIO | funcionario@example.com | password | Visualiza produtos |

---

## 📚 DOCUMENTAÇÃO ADICIONAL

- **Documentação Completa:** `CHECKLIST_DOCUMENTACAO_COMPLETA.md`
- **Implementação de Roles:** `IMPLEMENTACAO_ROLES_CAMADAS_SEGURANCA.md`
- **Resumo CRUD Produtos:** `RESUMO_AULA_CRUD_PRODUTOS.md`

---

## 👨‍💻 DESENVOLVEDOR

**Nome:** Josueh Elelyon  
**LinkedIn:** [Josueh Elelyon](www.linkedin.com/in/josueh-elelyon-5107ab13a)  
**GitHub:** [JosuehElelyon](https://github.com/JosuehElelyon)  
**Projeto:** [projeto_java_comparando_laravel](https://github.com/JosuehElelyon/projeto_java_comparando_laravel)

---

## 🏆 DIFERENCIAIS DESTE PROJETO

✅ **Arquitetura Limpa e Escalável**  
✅ **3 Camadas de Segurança (Route, Controller, View)**  
✅ **Sistema de Roles Completo (ADMIN, GESTOR, FUNCIONARIO)**  
✅ **Comparações Didáticas com Laravel**  
✅ **Código Autodocumentado com Comentários Claros**  
✅ **APIs Modernas (REST + GraphQL)**  
✅ **Upload de Arquivos Implementado**  
✅ **Sistema de Email Funcional**  
✅ **Design Responsivo e Moderno**  
✅ **Validações Server-Side Robustas**  
✅ **Seeds Automáticos para Desenvolvimento**  
✅ **Pronto para Produção (MySQL configurado)**

---

## 📄 LICENÇA

Este projeto é de código aberto e está disponível sob a licença MIT.

---

**Desenvolvido com ❤️ usando Java, Spring Boot e muito café ☕**
