# 🚀 **Como Testar as APIs REST e GraphQL**

## 📋 **Links Rápidos**

| Recurso | URL | Descrição |
|---|---|---|
| **🏠 Aplicação** | http://localhost:8080 | Página principal |
| **🔐 Login** | http://localhost:8080/auth/login | Tela de login |
| **📊 H2 Console** | http://localhost:8080/h2-console | Console do banco H2 |
| **🧪 Testador de APIs** | http://localhost:8080/api-tester.html | Interface visual para testar APIs |
| **🎯 GraphiQL** | http://localhost:8080/graphiql | Interface GraphQL interativa |

---

## 🌐 **1. Testando APIs REST**

### **Opção 1: Navegador** 🌍

Abra o navegador e cole as URLs:

```
http://localhost:8080/api/public/users
http://localhost:8080/api/public/products
http://localhost:8080/api/public/stats
http://localhost:8080/api/public/cep/01310100
```

### **Opção 2: PowerShell** 💻

```powershell
# Listar usuários
Invoke-RestMethod -Uri "http://localhost:8080/api/public/users" | ConvertTo-Json

# Listar produtos
Invoke-RestMethod -Uri "http://localhost:8080/api/public/products" | ConvertTo-Json

# Estatísticas
Invoke-RestMethod -Uri "http://localhost:8080/api/public/stats" | ConvertTo-Json

# Consultar CEP
Invoke-RestMethod -Uri "http://localhost:8080/api/public/cep/01310100" | ConvertTo-Json
```

### **Opção 3: Interface Visual** 🎨

1. Acesse: http://localhost:8080/api-tester.html
2. Clique nos botões para testar cada API
3. Veja os resultados em tempo real!

---

## 🎯 **2. Testando GraphQL**

### **Opção 1: GraphiQL (Recomendado)** 🌟

1. Acesse: http://localhost:8080/graphiql
2. Digite sua query no editor à esquerda
3. Clique no botão "Play" ▶️
4. Veja o resultado à direita!

**Exemplos de Queries:**

#### **Query 1: Listar usuários (apenas nomes)**
```graphql
query {
  users {
    name
  }
}
```

#### **Query 2: Listar usuários (nome + email)**
```graphql
query {
  users {
    id
    name
    email
  }
}
```

#### **Query 3: Buscar usuário específico**
```graphql
query {
  user(id: 1) {
    name
    email
  }
}
```

#### **Query 4: Listar produtos**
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

#### **Query 5: Produtos por categoria**
```graphql
query {
  productsByCategory(category: "ELETRONICOS") {
    name
    price
  }
}
```

#### **Query 6: Consultar CEP**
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

#### **Query 7: Múltiplos recursos de uma vez** ⚡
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
  }
}
```

### **Opção 2: PowerShell**

```powershell
# Query simples
$query = '{"query":"{ users { name email } }"}'
$headers = @{"Content-Type"="application/json"}
Invoke-RestMethod -Uri "http://localhost:8080/graphql" -Method Post -Body $query -Headers $headers | ConvertTo-Json

# Query com argumentos
$query = '{"query":"{ user(id: 1) { name email } }"}'
Invoke-RestMethod -Uri "http://localhost:8080/graphql" -Method Post -Body $query -Headers $headers | ConvertTo-Json

# Query múltipla
$query = @"
{
  "query": "{ users { name } products { name price } }"
}
"@
Invoke-RestMethod -Uri "http://localhost:8080/graphql" -Method Post -Body $query -Headers $headers | ConvertTo-Json
```

### **Opção 3: Interface Visual**

1. Acesse: http://localhost:8080/api-tester.html
2. Na seção **GraphQL**, clique em um dos botões de teste
3. Ou edite a query no editor e clique em "Executar Query"

---

## 📊 **3. Comparando REST vs GraphQL**

### **Exemplo: Buscar nome e email de usuários**

#### **REST API**
```http
GET /api/public/users
```
**Retorna:**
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
  }
]
```
✅ Retorna **APENAS** id, name e email (uso de DTO)

#### **GraphQL**
```graphql
query {
  users {
    name
    email
  }
}
```
**Retorna:**
```json
{
  "data": {
    "users": [
      {
        "name": "João Silva",
        "email": "joao@example.com"
      },
      {
        "name": "Maria Santos",
        "email": "maria@example.com"
      }
    ]
  }
}
```
✅ Retorna **EXATAMENTE** o que foi pedido (name e email)

---

## 🎨 **4. Ferramentas Úteis**

### **4.1 Testador Interativo** (Criado no projeto)
- **URL:** http://localhost:8080/api-tester.html
- **Recursos:**
  - Testar todas as APIs REST
  - Testar queries GraphQL predefinidas
  - Editor GraphQL customizado
  - Comparação de performance

### **4.2 GraphiQL** (Incluído no Spring Boot)
- **URL:** http://localhost:8080/graphiql
- **Recursos:**
  - Autocomplete inteligente
  - Documentação automática (explorer)
  - Histórico de queries
  - Syntax highlighting

### **4.3 H2 Console** (Banco de dados)
- **URL:** http://localhost:8080/h2-console
- **Credenciais:**
  - JDBC URL: `jdbc:h2:mem:testdb`
  - Username: `sa`
  - Password: (deixe em branco)

---

## 📚 **5. Queries GraphQL Avançadas**

### **Aliases (Apelidos)**
Buscar o mesmo recurso várias vezes com nomes diferentes:

```graphql
query {
  usuario1: user(id: 1) {
    name
  }
  usuario2: user(id: 2) {
    name
  }
  usuario3: user(id: 3) {
    name
  }
}
```

### **Fragments (Reutilização)**
```graphql
query {
  user1: user(id: 1) {
    ...userFields
  }
  user2: user(id: 2) {
    ...userFields
  }
}

fragment userFields on User {
  id
  name
  email
}
```

### **Variáveis**
```graphql
query GetUser($userId: ID!) {
  user(id: $userId) {
    name
    email
  }
}

# Variables:
{
  "userId": 1
}
```

---

## 🔍 **6. Explorando o Schema GraphQL**

### **Ver todos os tipos disponíveis:**
```graphql
query {
  __schema {
    types {
      name
      kind
    }
  }
}
```

### **Ver campos de um tipo específico:**
```graphql
query {
  __type(name: "User") {
    fields {
      name
      type {
        name
      }
    }
  }
}
```

---

## 📝 **7. Exemplos de CEPs para Testar**

| CEP | Endereço | Cidade |
|---|---|---|
| 01310-100 | Avenida Paulista | São Paulo/SP |
| 20040-020 | Praça XV de Novembro | Rio de Janeiro/RJ |
| 30130-000 | Praça Sete de Setembro | Belo Horizonte/MG |
| 40020-000 | Praça Castro Alves | Salvador/BA |
| 50010-000 | Praça do Derby | Recife/PE |

---

## 🎯 **8. Próximos Passos**

1. ✅ **APIs REST criadas e funcionando**
2. ✅ **GraphQL configurado e operacional**
3. ✅ **Integração com API externa (ViaCEP)**
4. ✅ **Interface de teste criada**
5. ✅ **Documentação completa**

**Agora você pode:**
- Comparar REST e GraphQL na prática
- Entender quando usar cada um
- Ver as vantagens e desvantagens
- Testar com dados reais

---

## 🆘 **Problemas Comuns**

### **Erro 403 Forbidden**
- **Causa:** Spring Security bloqueando a rota
- **Solução:** Verifique se a rota está em `permitAll()` no `SecurityConfig.java`

### **GraphQL retorna null**
- **Causa:** Dado não existe no banco
- **Solução:** Verifique se o seeding foi executado corretamente

### **CORS Error**
- **Causa:** Requisição de domínio diferente
- **Solução:** Configure CORS no Spring Security (já está configurado no projeto)

---

**🎓 Aprenda fazendo! Teste todas as APIs e compare os resultados!** 🚀
