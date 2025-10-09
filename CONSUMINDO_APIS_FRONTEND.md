# 🎨 **Consumindo as APIs em Aplicações Frontend**

## 📋 **Índice**
1. [JavaScript Vanilla](#javascript-vanilla)
2. [React](#react)
3. [Vue.js](#vuejs)
4. [Angular](#angular)
5. [Laravel Blade](#laravel-blade)

---

## 🟨 **1. JavaScript Vanilla**

### **1.1 REST API - Fetch**

```javascript
// Listar usuários
async function getUsers() {
    try {
        const response = await fetch('http://localhost:8080/api/public/users');
        const users = await response.json();
        console.log(users);
        return users;
    } catch (error) {
        console.error('Erro ao buscar usuários:', error);
    }
}

// Listar produtos
async function getProducts() {
    const response = await fetch('http://localhost:8080/api/public/products');
    const products = await response.json();
    return products;
}

// Consultar CEP
async function consultarCep(cep) {
    const response = await fetch(`http://localhost:8080/api/public/cep/${cep}`);
    const endereco = await response.json();
    return endereco;
}

// Usar
getUsers().then(users => {
    users.forEach(user => {
        console.log(`${user.name} - ${user.email}`);
    });
});
```

### **1.2 GraphQL - Fetch**

```javascript
// Query GraphQL
async function graphqlQuery(query) {
    try {
        const response = await fetch('http://localhost:8080/graphql', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ query })
        });
        
        const result = await response.json();
        return result.data;
    } catch (error) {
        console.error('Erro GraphQL:', error);
    }
}

// Listar usuários
const query = `
    query {
        users {
            name
            email
        }
    }
`;

graphqlQuery(query).then(data => {
    console.log(data.users);
});

// Buscar usuário específico
const userQuery = `
    query {
        user(id: 1) {
            name
            email
        }
    }
`;

graphqlQuery(userQuery).then(data => {
    console.log(data.user);
});
```

---

## ⚛️ **2. React**

### **2.1 REST API - useEffect + fetch**

```jsx
import { useState, useEffect } from 'react';

function UserList() {
    const [users, setUsers] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetch('http://localhost:8080/api/public/users')
            .then(response => response.json())
            .then(data => {
                setUsers(data);
                setLoading(false);
            })
            .catch(error => {
                console.error('Erro:', error);
                setLoading(false);
            });
    }, []);

    if (loading) return <div>Carregando...</div>;

    return (
        <div>
            <h1>Lista de Usuários</h1>
            <ul>
                {users.map(user => (
                    <li key={user.id}>
                        {user.name} - {user.email}
                    </li>
                ))}
            </ul>
        </div>
    );
}
```

### **2.2 REST API - Axios**

```jsx
import { useState, useEffect } from 'react';
import axios from 'axios';

function ProductList() {
    const [products, setProducts] = useState([]);

    useEffect(() => {
        axios.get('http://localhost:8080/api/public/products')
            .then(response => setProducts(response.data))
            .catch(error => console.error(error));
    }, []);

    return (
        <div>
            <h1>Produtos</h1>
            {products.map(product => (
                <div key={product.id}>
                    <h3>{product.name}</h3>
                    <p>{product.description}</p>
                    <p>R$ {product.price}</p>
                </div>
            ))}
        </div>
    );
}
```

### **2.3 GraphQL - Apollo Client**

**Instalação:**
```bash
npm install @apollo/client graphql
```

**Configuração:**
```jsx
import { ApolloClient, InMemoryCache, ApolloProvider, gql, useQuery } from '@apollo/client';

// Configurar cliente Apollo
const client = new ApolloClient({
    uri: 'http://localhost:8080/graphql',
    cache: new InMemoryCache()
});

// Query GraphQL
const GET_USERS = gql`
    query GetUsers {
        users {
            id
            name
            email
        }
    }
`;

// Componente
function UserList() {
    const { loading, error, data } = useQuery(GET_USERS);

    if (loading) return <p>Carregando...</p>;
    if (error) return <p>Erro: {error.message}</p>;

    return (
        <div>
            <h1>Usuários (GraphQL)</h1>
            {data.users.map(user => (
                <div key={user.id}>
                    <p>{user.name} - {user.email}</p>
                </div>
            ))}
        </div>
    );
}

// App principal
function App() {
    return (
        <ApolloProvider client={client}>
            <UserList />
        </ApolloProvider>
    );
}
```

---

## 🟢 **3. Vue.js**

### **3.1 REST API - Composition API**

```vue
<template>
  <div>
    <h1>Lista de Usuários</h1>
    <div v-if="loading">Carregando...</div>
    <ul v-else>
      <li v-for="user in users" :key="user.id">
        {{ user.name }} - {{ user.email }}
      </li>
    </ul>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';

const users = ref([]);
const loading = ref(true);

onMounted(async () => {
  try {
    const response = await fetch('http://localhost:8080/api/public/users');
    users.value = await response.json();
  } catch (error) {
    console.error('Erro:', error);
  } finally {
    loading.value = false;
  }
});
</script>
```

### **3.2 REST API - Axios + Options API**

```vue
<template>
  <div>
    <h1>Produtos</h1>
    <div v-for="product in products" :key="product.id">
      <h3>{{ product.name }}</h3>
      <p>{{ product.description }}</p>
      <p>R$ {{ product.price }}</p>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  data() {
    return {
      products: []
    };
  },
  async mounted() {
    try {
      const response = await axios.get('http://localhost:8080/api/public/products');
      this.products = response.data;
    } catch (error) {
      console.error('Erro:', error);
    }
  }
};
</script>
```

### **3.3 GraphQL - Vue Apollo**

**Instalação:**
```bash
npm install @vue/apollo-composable @apollo/client graphql
```

**Configuração:**
```js
// main.js
import { ApolloClient, InMemoryCache } from '@apollo/client/core';
import { createApolloProvider } from '@vue/apollo-option';

const apolloClient = new ApolloClient({
  uri: 'http://localhost:8080/graphql',
  cache: new InMemoryCache()
});

const apolloProvider = createApolloProvider({
  defaultClient: apolloClient
});

app.use(apolloProvider);
```

**Componente:**
```vue
<template>
  <div>
    <h1>Usuários (GraphQL)</h1>
    <div v-if="loading">Carregando...</div>
    <ul v-else>
      <li v-for="user in users" :key="user.id">
        {{ user.name }} - {{ user.email }}
      </li>
    </ul>
  </div>
</template>

<script setup>
import { useQuery } from '@vue/apollo-composable';
import gql from 'graphql-tag';

const GET_USERS = gql`
  query GetUsers {
    users {
      id
      name
      email
    }
  }
`;

const { result, loading } = useQuery(GET_USERS);
const users = computed(() => result.value?.users ?? []);
</script>
```

---

## 🔴 **4. Angular**

### **4.1 REST API - HttpClient**

**user.service.ts**
```typescript
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

interface User {
  id: number;
  name: string;
  email: string;
}

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private apiUrl = 'http://localhost:8080/api/public';

  constructor(private http: HttpClient) {}

  getUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiUrl}/users`);
  }

  getProducts(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/products`);
  }
}
```

**user-list.component.ts**
```typescript
import { Component, OnInit } from '@angular/core';
import { UserService } from './user.service';

@Component({
  selector: 'app-user-list',
  template: `
    <h1>Lista de Usuários</h1>
    <ul>
      <li *ngFor="let user of users">
        {{ user.name }} - {{ user.email }}
      </li>
    </ul>
  `
})
export class UserListComponent implements OnInit {
  users: any[] = [];

  constructor(private userService: UserService) {}

  ngOnInit(): void {
    this.userService.getUsers().subscribe(
      data => this.users = data,
      error => console.error('Erro:', error)
    );
  }
}
```

### **4.2 GraphQL - Apollo Angular**

**Instalação:**
```bash
npm install apollo-angular @apollo/client graphql
```

**Configuração:**
```typescript
// app.module.ts
import { ApolloModule, APOLLO_OPTIONS } from 'apollo-angular';
import { HttpLink } from 'apollo-angular/http';
import { InMemoryCache } from '@apollo/client/core';

@NgModule({
  imports: [ApolloModule],
  providers: [
    {
      provide: APOLLO_OPTIONS,
      useFactory: (httpLink: HttpLink) => {
        return {
          cache: new InMemoryCache(),
          link: httpLink.create({
            uri: 'http://localhost:8080/graphql',
          }),
        };
      },
      deps: [HttpLink],
    },
  ],
})
export class AppModule {}
```

**Componente:**
```typescript
import { Component, OnInit } from '@angular/core';
import { Apollo, gql } from 'apollo-angular';

const GET_USERS = gql`
  query GetUsers {
    users {
      id
      name
      email
    }
  }
`;

@Component({
  selector: 'app-user-list',
  template: `
    <h1>Usuários (GraphQL)</h1>
    <ul>
      <li *ngFor="let user of users">
        {{ user.name }} - {{ user.email }}
      </li>
    </ul>
  `
})
export class UserListComponent implements OnInit {
  users: any[] = [];

  constructor(private apollo: Apollo) {}

  ngOnInit(): void {
    this.apollo
      .watchQuery({ query: GET_USERS })
      .valueChanges
      .subscribe(({ data }: any) => {
        this.users = data.users;
      });
  }
}
```

---

## 🟠 **5. Laravel Blade (Backend Rendering)**

### **5.1 REST API - Http Client**

**Controller:**
```php
<?php

namespace App\Http\Controllers;

use Illuminate\Support\Facades\Http;

class ApiController extends Controller
{
    public function users()
    {
        // Consumir API REST do Spring Boot
        $response = Http::get('http://localhost:8080/api/public/users');
        $users = $response->json();
        
        return view('users.index', ['users' => $users]);
    }
    
    public function products()
    {
        $response = Http::get('http://localhost:8080/api/public/products');
        $products = $response->json();
        
        return view('products.index', ['products' => $products]);
    }
}
```

**View (users/index.blade.php):**
```blade
<!DOCTYPE html>
<html>
<head>
    <title>Usuários</title>
</head>
<body>
    <h1>Lista de Usuários</h1>
    <ul>
        @foreach($users as $user)
            <li>{{ $user['name'] }} - {{ $user['email'] }}</li>
        @endforeach
    </ul>
</body>
</html>
```

### **5.2 GraphQL - Guzzle**

**Instalação:**
```bash
composer require guzzlehttp/guzzle
```

**Controller:**
```php
<?php

namespace App\Http\Controllers;

use GuzzleHttp\Client;

class GraphQLController extends Controller
{
    public function users()
    {
        $client = new Client();
        
        $query = '
            query {
                users {
                    name
                    email
                }
            }
        ';
        
        $response = $client->post('http://localhost:8080/graphql', [
            'json' => ['query' => $query],
            'headers' => ['Content-Type' => 'application/json']
        ]);
        
        $result = json_decode($response->getBody(), true);
        $users = $result['data']['users'];
        
        return view('users.index', ['users' => $users]);
    }
}
```

---

## 🔄 **6. Comparação de Código**

### **REST API**

| Framework | Complexidade | Linhas de Código |
|---|---|---|
| JavaScript Vanilla | ⭐ Simples | ~10 linhas |
| React | ⭐⭐ Médio | ~20 linhas |
| Vue | ⭐⭐ Médio | ~20 linhas |
| Angular | ⭐⭐⭐ Complexo | ~30 linhas |
| Laravel | ⭐ Simples | ~15 linhas |

### **GraphQL**

| Framework | Complexidade | Linhas de Código |
|---|---|---|
| JavaScript Vanilla | ⭐⭐ Médio | ~15 linhas |
| React + Apollo | ⭐⭐⭐ Complexo | ~40 linhas |
| Vue + Apollo | ⭐⭐⭐ Complexo | ~40 linhas |
| Angular + Apollo | ⭐⭐⭐⭐ Muito Complexo | ~50 linhas |
| Laravel + Guzzle | ⭐⭐ Médio | ~25 linhas |

---

## 🎯 **7. Quando Usar Cada Abordagem**

### **Use REST quando:**
- ✅ Projeto simples
- ✅ Time sem experiência com GraphQL
- ✅ Não precisa de queries complexas

### **Use GraphQL quando:**
- ✅ Múltiplos clientes (mobile, web, desktop)
- ✅ Precisa de flexibilidade nas queries
- ✅ Quer evitar over-fetching
- ✅ Aplicação complexa com muitos relacionamentos

---

## 📚 **8. Recursos Adicionais**

- **REST:** https://developer.mozilla.org/pt-BR/docs/Web/API/Fetch_API
- **GraphQL:** https://graphql.org/learn/
- **Apollo Client:** https://www.apollographql.com/docs/react/
- **Axios:** https://axios-http.com/

---

**🎓 Escolha a tecnologia que melhor se adequa ao seu projeto!** 🚀
