# 🎨 GUIA VISUAL: CRUD de Produtos com Upload de Imagem

## 📐 Para alunos visuais com dislexia - Diagramas e fluxogramas

---

## 🗺️ MAPA MENTAL DO PROJETO

```
                    🌐 APLICAÇÃO WEB
                          |
                          |
        ┌─────────────────┴─────────────────┐
        |                                   |
    👤 USUÁRIO                          🖥️ SERVIDOR
        |                                   |
        |                                   |
    Acessa /products                   Spring Boot
        |                                   |
        ├─── 📋 Lista                      |
        ├─── 👁️ Visualizar                 |
        ├─── ➕ Criar                       |
        ├─── ✏️ Editar                      |
        └─── 🗑️ Deletar                     |
                                            |
                    ┌───────────────────────┴───────────────────────┐
                    |                       |                       |
              📁 Controller           📁 Service              📁 Repository
                    |                       |                       |
          ProductController       FileUploadService           ProductRepository
                    |                       |                       |
                    |                       |                       |
            Recebe requisições      Gerencia uploads         Acessa banco H2
            Valida dados            Salva arquivos          Salva/busca produtos
            Retorna views           Deleta arquivos
                                            |
                                            |
                                    ┌───────┴────────┐
                                    |                |
                              💾 DISCO          🗄️ BANCO
                                    |                |
                            uploads/products/     Product
                              abc123.jpg          ├─ id
                              xyz789.png          ├─ name
                                                  ├─ price
                                                  ├─ quantity
                                                  ├─ category
                                                  └─ imagePath ← "products/abc123.jpg"
```

---

## 🔄 FLUXO DE CRIAÇÃO DE PRODUTO (Visual)

```
┌─────────────────────────────────────────────────────────────────────────┐
│ 1️⃣ USUÁRIO ACESSA FORMULÁRIO                                            │
│                                                                          │
│    👤 Navegador                    🖥️ Servidor                           │
│         |                               |                                │
│         | GET /products/new             |                                │
│         |------------------------------>|                                │
│         |                               |                                │
│         |                               | ProductController.create()     │
│         |                               | Cria Product vazio             │
│         |                               |                                │
│         | HTML com formulário           |                                │
│         |<------------------------------|                                │
│         |                               |                                │
│    📝 form.html exibido                |                                │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ 2️⃣ USUÁRIO PREENCHE E ENVIA                                             │
│                                                                          │
│    👤 Usuário preenche:                                                  │
│         - Nome: "Notebook Dell"                                          │
│         - Categoria: "Eletrônicos"                                       │
│         - Preço: 2999.99                                                 │
│         - Quantidade: 10                                                 │
│         - 📸 Seleciona imagem: notebook.jpg                              │
│                                                                          │
│    ✨ JavaScript mostra PREVIEW da imagem                                │
│                                                                          │
│    👤 Clica "💾 Criar Produto"                                           │
│         |                                                                │
│         | POST /products                                                │
│         | Content-Type: multipart/form-data                             │
│         | Body:                                                          │
│         |   - product (JSON)                                             │
│         |   - imageFile (binário)                                        │
│         |------------------------------>                                 │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ 3️⃣ SERVIDOR PROCESSA UPLOAD                                             │
│                                                                          │
│    🖥️ ProductController.store()                                          │
│         |                                                                │
│         | 1. Recebe Product + MultipartFile                             │
│         |                                                                │
│         | 2. Valida campos (@Valid)                                      │
│         |    ✅ Nome não vazio?                                          │
│         |    ✅ Preço > 0?                                               │
│         |    ✅ Quantidade >= 0?                                         │
│         |                                                                │
│         | 3. Chama FileUploadService.saveFile()                         │
│         |------------------------------>                                 │
│                                                                          │
│    🔧 FileUploadService                                                  │
│         |                                                                │
│         | 1. Valida imagem                                               │
│         |    ✅ É JPEG/PNG/GIF/WEBP?                                     │
│         |    ✅ Tamanho < 5MB?                                           │
│         |                                                                │
│         | 2. Gera nome único                                             │
│         |    UUID.randomUUID() + "-" + "notebook.jpg"                   │
│         |    = "abc123-notebook.jpg"                                     │
│         |                                                                │
│         | 3. Cria diretório (se não existir)                            │
│         |    uploads/products/                                           │
│         |                                                                │
│         | 4. Salva arquivo no disco 💾                                   │
│         |    C:/.../uploads/products/abc123-notebook.jpg                │
│         |                                                                │
│         | 5. Retorna caminho relativo                                    │
│         |    "products/abc123-notebook.jpg"                              │
│         |<------------------------------|                                │
│                                                                          │
│    🖥️ ProductController (continua)                                       │
│         |                                                                │
│         | 4. product.setImagePath("products/abc123-notebook.jpg")      │
│         |                                                                │
│         | 5. productService.save(product) salva no banco 🗄️             │
│         |                                                                │
│         | 6. addFlashAttribute("success", "✅ Criado!")                 │
│         |                                                                │
│         | 7. return "redirect:/products"                                │
│         |<------------------------------|                                │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ 4️⃣ USUÁRIO VÊ RESULTADO                                                 │
│                                                                          │
│    👤 Navegador redireciona para /products                               │
│         |                                                                │
│         | GET /products                                                 │
│         |------------------------------>                                 │
│         |                               |                                │
│         |                               | ProductController.index()      │
│         |                               | Busca todos os produtos        │
│         |                               |                                │
│         | HTML com lista de produtos    |                                │
│         |<------------------------------|                                │
│         |                                                                │
│    📋 index.html exibido:                                                │
│         ┌─────────────────────────────┐                                 │
│         │ 📦 Notebook Dell            │                                 │
│         │ 🖼️ [IMAGEM DO NOTEBOOK]     │                                 │
│         │ 💰 R$ 2.999,99              │                                 │
│         │ 📦 10 unidades              │                                 │
│         │ [👁️ Ver] [✏️ Editar] [🗑️]   │                                 │
│         └─────────────────────────────┘                                 │
│                                                                          │
│    ✅ Mensagem: "Produto criado com sucesso!"                            │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 🎯 COMO A IMAGEM É SERVIDA?

```
┌──────────────────────────────────────────────────────────────────┐
│ USUÁRIO ACESSA index.html                                        │
│                                                                   │
│ Thymeleaf renderiza:                                             │
│ <img th:src="@{/uploads/products/abc123-notebook.jpg}">         │
│                                                                   │
│ HTML gerado:                                                     │
│ <img src="http://localhost:8080/uploads/products/abc123.jpg">   │
└──────────────────────────────────────────────────────────────────┘
                            |
                            | Navegador faz nova requisição
                            |
                            ↓
┌──────────────────────────────────────────────────────────────────┐
│ SERVIDOR RECEBE: GET /uploads/products/abc123-notebook.jpg      │
│                                                                   │
│ 1️⃣ Spring Security verifica                                      │
│    ✅ .requestMatchers("/uploads/**").permitAll()                │
│    → Liberado! (não precisa login)                               │
│                                                                   │
│ 2️⃣ WebConfig mapeia                                              │
│    /uploads/** → file:///C:/.../uploads                          │
│                                                                   │
│ 3️⃣ Spring encontra arquivo físico                                │
│    C:\...\uploads\products\abc123-notebook.jpg                   │
│                                                                   │
│ 4️⃣ Spring retorna arquivo                                        │
│    Content-Type: image/jpeg                                      │
│    Body: [bytes da imagem]                                       │
└──────────────────────────────────────────────────────────────────┘
                            |
                            | Navegador recebe imagem
                            |
                            ↓
┌──────────────────────────────────────────────────────────────────┐
│ NAVEGADOR EXIBE                                                   │
│                                                                   │
│    🖼️ [IMAGEM DO NOTEBOOK APARECE!]                              │
└──────────────────────────────────────────────────────────────────┘
```

---

## 📊 BANCO DE DADOS

### Tabela PRODUCTS

```
┌────┬───────────────────┬─────────────┬──────────┬──────────┬──────────────────────────────────┐
│ ID │ NAME              │ CATEGORY    │ PRICE    │ QUANTITY │ IMAGE_PATH                       │
├────┼───────────────────┼─────────────┼──────────┼──────────┼──────────────────────────────────┤
│ 1  │ Notebook Dell     │ Eletrônicos │ 2999.99  │ 10       │ products/abc123-notebook.jpg     │
├────┼───────────────────┼─────────────┼──────────┼──────────┼──────────────────────────────────┤
│ 2  │ Mouse Logitech    │ Eletrônicos │ 89.90    │ 50       │ products/def456-mouse.png        │
├────┼───────────────────┼─────────────┼──────────┼──────────┼──────────────────────────────────┤
│ 3  │ Livro Java 17     │ Livros      │ 79.90    │ 15       │ products/ghi789-livro.jpg        │
├────┼───────────────────┼─────────────┼──────────┼──────────┼──────────────────────────────────┤
│ 4  │ Cadeira Gamer     │ Móveis      │ 899.00   │ 5        │ NULL                             │
└────┴───────────────────┴─────────────┴──────────┴──────────┴──────────────────────────────────┘
                                                                     ↑
                                                              Produto sem imagem
```

**Campos importantes:**
- `IMAGE_PATH`: Caminho RELATIVO (não absoluto!)
- `NULL`: Produto pode não ter imagem (opcional)

---

## 🗂️ DIRETÓRIO DE UPLOADS

```
uploads/
└── products/
    ├── abc123-def456-notebook.jpg        ← Produto 1
    ├── def456-ghi789-mouse.png           ← Produto 2
    ├── ghi789-jkl012-livro.jpg           ← Produto 3
    └── xyz789-old-notebook.jpg           ← ⚠️ ÓRFÃO (produto deletado)

💡 NOTA: Idealmente, ao deletar produto, deletamos a imagem também!
```

---

## 🔀 COMPARAÇÃO: 1 Controller vs 2 Controllers

### ❌ PROBLEMA (2 Controllers):

```
┌─────────────────────────────────────────────────────────┐
│ ProductController.java                                  │
│                                                          │
│ @Controller                                              │
│ @RequestMapping("/products")  ← Mapeia /products        │
│ public class ProductController {                         │
│     // Métodos SEM upload de imagem                     │
│ }                                                        │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│ ProductControllerNew.java                               │
│                                                          │
│ @Controller                                              │
│ @RequestMapping("/products")  ← TAMBÉM mapeia /products!│
│ public class ProductController {  ← MESMO NOME!          │
│     // Métodos COM upload de imagem                     │
│ }                                                        │
└─────────────────────────────────────────────────────────┘

                  ⚠️ CONFLITO! ⚠️

Spring Boot não sabe qual usar quando acessamos /products!
Resultado: ERRO ou comportamento imprevisível
```

### ✅ SOLUÇÃO (1 Controller):

```
┌─────────────────────────────────────────────────────────┐
│ ProductController.java                                  │
│                                                          │
│ @Controller                                              │
│ @RequestMapping("/products")  ← ÚNICO mapeamento        │
│ public class ProductController {                         │
│     // TODOS os métodos com upload de imagem            │
│     // index(), show(), create(), store(), etc.         │
│ }                                                        │
└─────────────────────────────────────────────────────────┘

                  ✅ SEM CONFLITO! ✅

Spring Boot sabe exatamente qual controller usar!
```

---

## 📐 ARQUITETURA MVC

```
┌─────────────────────────────────────────────────────────────────────────┐
│                          USUÁRIO                                         │
│                             👤                                           │
│                             |                                            │
│                    Acessa http://localhost:8080/products                │
│                             |                                            │
└─────────────────────────────┼────────────────────────────────────────────┘
                              |
┌─────────────────────────────┼────────────────────────────────────────────┐
│                          CONTROLLER                                      │
│                             |                                            │
│                    ProductController.java                               │
│                             |                                            │
│    ┌────────────────────────┼─────────────────────────┐                 │
│    |   index()     show()   |  create()  store()      |                 │
│    |   edit()      update() |  delete()               |                 │
│    └────────────────────────┼─────────────────────────┘                 │
│                             |                                            │
└─────────────────────────────┼────────────────────────────────────────────┘
                              |
                    ┌─────────┴─────────┐
                    |                   |
┌───────────────────┼─────┐   ┌─────────┼───────────────────┐
│              SERVICE     │   │      SERVICE                │
│                   |      │   │         |                   │
│     ProductService.java  │   │  FileUploadService.java    │
│                   |      │   │         |                   │
│  - findAll()      |      │   │  - saveFile()              │
│  - findById()     |      │   │  - deleteFile()            │
│  - save()         |      │   │  - isImageFile()           │
│  - deleteById()   |      │   │  - isFileSizeValid()       │
│                   |      │   │         |                   │
└───────────────────┼──────┘   └─────────┼───────────────────┘
                    |                    |
┌───────────────────┼──────┐   ┌─────────┼───────────────────┐
│              REPOSITORY  │   │      FILE SYSTEM            │
│                   |      │   │         |                   │
│  ProductRepository.java  │   │   uploads/products/        │
│                   |      │   │         |                   │
│  - JpaRepository  |      │   │   - abc123.jpg             │
│  - Métodos CRUD   |      │   │   - def456.png             │
│                   |      │   │   - ...                    │
└───────────────────┼──────┘   └─────────┼───────────────────┘
                    |                    |
┌───────────────────┼────────────────────┼───────────────────┐
│                DATABASE                |     DISK           │
│                   |                    |                   │
│    H2 (em memória)|                    💾                  │
│                   |                                        │
│    Table: PRODUCTS                                         │
│    - id                                                    │
│    - name                                                  │
│    - price                                                 │
│    - quantity                                              │
│    - category                                              │
│    - image_path ← "products/abc123.jpg"                   │
└────────────────────────────────────────────────────────────┘
```

---

## 🎨 FLUXO DAS VIEWS (Thymeleaf)

```
┌─────────────────────────────────────────────────────────────────┐
│ 📋 index.html (Lista de Produtos)                               │
│                                                                  │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐                      │
│  │ 🖼️ [IMG]  │  │ 🖼️ [IMG]  │  │ 🖼️ [IMG]  │                      │
│  │ Notebook │  │ Mouse    │  │ Livro    │                      │
│  │ R$ 2999  │  │ R$ 89.90 │  │ R$ 79.90 │                      │
│  │ [Ver]    │  │ [Ver]    │  │ [Ver]    │                      │
│  └──────────┘  └──────────┘  └──────────┘                      │
│                                                                  │
│  [➕ Criar Novo Produto]                                         │
│                                                                  │
│  Clique "Ver" →                                                 │
└─────────────────────────────────────────────────────────────────┘
                    |
                    ↓
┌─────────────────────────────────────────────────────────────────┐
│ 👁️ show.html (Visualizar Produto)                               │
│                                                                  │
│    🖼️ [IMAGEM GRANDE 500x500]                                   │
│                                                                  │
│    📦 Notebook Dell                                              │
│    💰 R$ 2.999,99                                                │
│    📂 Eletrônicos                                                │
│    📦 10 unidades em estoque                                     │
│    📝 Descrição: ...                                             │
│                                                                  │
│    [✏️ Editar] [🗑️ Deletar] [⬅️ Voltar]                          │
│                                                                  │
│  Clique "Editar" →                                              │
└─────────────────────────────────────────────────────────────────┘
                    |
                    ↓
┌─────────────────────────────────────────────────────────────────┐
│ 📝 form.html (Formulário Criar/Editar)                          │
│                                                                  │
│  🏷️ Nome: [Notebook Dell.................]                      │
│  📂 Categoria: [Eletrônicos ▼]                                  │
│  💰 Preço: [2999.99]                                             │
│  📦 Quantidade: [10]                                             │
│  📝 Descrição: [....................]                           │
│                                                                  │
│  📸 Imagem Atual:                                                │
│     🖼️ [THUMBNAIL da imagem atual]                              │
│                                                                  │
│  📁 Nova Imagem: [Escolher arquivo...]                          │
│                                                                  │
│  👁️ PREVIEW:                                                     │
│     🖼️ [MOSTRA IMAGEM SELECIONADA]                              │
│                                                                  │
│  [💾 Salvar] [❌ Cancelar]                                       │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🔐 SEGURANÇA (SecurityConfig)

### ANTES (Imagens bloqueadas):

```
┌───────────────────────────────────────────┐
│ Spring Security                           │
│                                           │
│ ✅ /css/**          → PÚBLICO             │
│ ✅ /js/**           → PÚBLICO             │
│ ✅ /images/**       → PÚBLICO             │
│ ❌ /uploads/**      → BLOQUEADO! (403)    │
│ 🔒 /products/**     → REQUER LOGIN        │
└───────────────────────────────────────────┘

Resultado: Imagens não carregam! 😢
```

### DEPOIS (Imagens liberadas):

```
┌───────────────────────────────────────────┐
│ Spring Security                           │
│                                           │
│ ✅ /css/**          → PÚBLICO             │
│ ✅ /js/**           → PÚBLICO             │
│ ✅ /images/**       → PÚBLICO             │
│ ✅ /uploads/**      → PÚBLICO! ← NOVO     │
│ 🔒 /products/**     → REQUER LOGIN        │
└───────────────────────────────────────────┘

Resultado: Imagens carregam perfeitamente! 🎉
```

---

## 🎯 RESUMO VISUAL

```
┌────────────────────────────────────────────────────────────────────┐
│                        FLUXO COMPLETO                              │
│                                                                     │
│  1. Usuário preenche formulário + seleciona imagem                │
│                          ↓                                          │
│  2. JavaScript mostra preview                                      │
│                          ↓                                          │
│  3. Usuário clica "Salvar"                                         │
│                          ↓                                          │
│  4. POST para ProductController                                    │
│                          ↓                                          │
│  5. FileUploadService valida e salva imagem no disco              │
│                          ↓                                          │
│  6. Caminho salvo no banco (image_path)                           │
│                          ↓                                          │
│  7. Redirect para /products                                        │
│                          ↓                                          │
│  8. Lista exibe produtos com imagens                               │
│                          ↓                                          │
│  9. WebConfig serve arquivos de uploads/                          │
│                          ↓                                          │
│ 10. SecurityConfig permite acesso a /uploads/**                   │
│                          ↓                                          │
│ 11. ✅ Imagem aparece no navegador!                                │
└────────────────────────────────────────────────────────────────────┘
```

---

## 📚 LEGENDAS

| Emoji | Significado |
|-------|-------------|
| 👤 | Usuário |
| 🖥️ | Servidor / Backend |
| 💾 | Disco / File System |
| 🗄️ | Banco de Dados |
| 📋 | Lista / Index |
| 👁️ | Visualizar / Show |
| ✏️ | Editar / Update |
| ➕ | Criar / Create |
| 🗑️ | Deletar / Delete |
| 📸 | Imagem / Upload |
| 🖼️ | Thumbnail / Preview |
| ✅ | Sucesso / Permitido |
| ❌ | Erro / Bloqueado |
| ⚠️ | Aviso / Atenção |
| 🔒 | Protegido / Requer Login |
| 🔓 | Público / Sem Login |
| 💰 | Preço |
| 📦 | Produto / Estoque |
| 📂 | Categoria |
| 🏷️ | Nome / Tag |

---

**🎓 Use este guia visual sempre que precisar lembrar como funciona o upload de imagens!**
