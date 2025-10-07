package com.portfolio.crud.service.collections;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.portfolio.crud.model.Product;

/**
 * Demonstração de Collections em Java
 * Paralelo Laravel: Illuminate\Support\Collection
 * 
 * Java Collections = Laravel Collections (mas tipadas)
 */
@Service
public class CollectionsService {

    /**
     * ARRAYLIST vs LINKEDLIST
     * ArrayList = array dinâmico (como array PHP)
     * LinkedList = lista ligada (melhor para inserções)
     */
    public void exemploListasBasicas() {
        // ArrayList - acesso rápido por índice
        List<String> arrayList = new ArrayList<>(); // Similar ao [] no PHP
        arrayList.add("produto1");
        arrayList.add("produto2");
        
        // LinkedList - inserções/remoções rápidas
        LinkedList<String> linkedList = new LinkedList<>(); // Sem equivalente direto no PHP
        linkedList.add("primeiro");
        linkedList.addFirst("novo primeiro"); // Método específico de LinkedList
    }

    /**
     * HASHMAP vs LINKEDHASHMAP vs TREEMAP
     * Equivalente aos arrays associativos do PHP
     */
    public void exemploMapas() {
        // HashMap - não mantém ordem (como array PHP comum)
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("produtos", 10);
        hashMap.put("usuarios", 5);
        
        // LinkedHashMap - mantém ordem de inserção
        Map<String, Integer> linkedHashMap = new LinkedHashMap<>(); // Como collect()->toArray() no Laravel
        linkedHashMap.put("primeiro", 1);
        linkedHashMap.put("segundo", 2);
        
        // TreeMap - mantém ordem alfabética das chaves
        Map<String, Integer> treeMap = new TreeMap<>(); // Como ksort() no PHP
        treeMap.put("zebra", 1);
        treeMap.put("abelha", 2); // Ficará ordenado: abelha, zebra
    }

    /**
     * SET - Coleção sem duplicatas
     * Similar ao array_unique() do PHP
     */
    public void exemploSets() {
        // HashSet - sem ordem, sem duplicatas
        Set<String> categorias = new HashSet<>(); // Como array_unique() no PHP
        categorias.add("Eletrônicos");
        categorias.add("Roupas");
        categorias.add("Eletrônicos"); // Não será adicionado novamente
        
        // LinkedHashSet - mantém ordem de inserção
        Set<String> categoriasOrdenadas = new LinkedHashSet<>();
        categoriasOrdenadas.add("Primeiro");
        categoriasOrdenadas.add("Segundo");
    }

    /**
     * QUEUE - Fila (FIFO)
     * Similar ao Queue::push() do Laravel
     */
    public void exemploQueue() {
        // Fila comum
        Queue<String> filaProcessamento = new LinkedList<>(); // Laravel: Queue::push()
        filaProcessamento.offer("tarefa1"); // Adicionar à fila
        filaProcessamento.offer("tarefa2");
        
        String proximaTarefa = filaProcessamento.poll(); // Remover da fila (FIFO)
        
        // Fila com prioridade
        Queue<Integer> filaPrioridade = new PriorityQueue<>(); // Sem equivalente direto no Laravel
        filaPrioridade.offer(3);
        filaPrioridade.offer(1);
        filaPrioridade.offer(2);
        // Sairá na ordem: 1, 2, 3 (menor prioridade primeiro)
    }

    /**
     * COLLECTIONS UTILITÁRIAS
     * Similar aos helper methods do Laravel Collection
     */
    public void exemploCollectionsUtils() {
        List<String> lista = Arrays.asList("c", "a", "b");
        
        // Ordenação - similar ao sort() do Laravel
        Collections.sort(lista); // Ordena in-place
        
        // Busca binária - similar ao search() do Laravel  
        int indice = Collections.binarySearch(lista, "b");
        
        // Embaralhar - similar ao shuffle() do Laravel
        Collections.shuffle(lista);
        
        // Lista imutável - similar ao readonly no Laravel
        List<String> listaImutavel = Collections.unmodifiableList(lista);
        
        // Singleton - lista com um elemento
        List<String> singleton = Collections.singletonList("único");
    }

    /**
     * PROCESSAMENTO DE PRODUTOS COM COLLECTIONS
     * Exemplo prático aplicado ao nosso CRUD
     */
    public Map<String, List<Product>> agruparProdutosPorCategoria(List<Product> produtos) {
        // Equivalent Laravel: $products->groupBy('category')
        return produtos.stream()
                .collect(Collectors.groupingBy(Product::getCategory));
    }

    /**
     * CACHE COM COLLECTIONS
     * Similar ao Cache::remember() do Laravel
     */
    private final Map<String, Object> cache = new ConcurrentHashMap<>(); // Thread-safe
    
    @SuppressWarnings("unchecked")
    public <T> T buscarComCache(String chave, java.util.function.Supplier<T> fornecedor) {
        // Similar ao Cache::remember() do Laravel
        return (T) cache.computeIfAbsent(chave, k -> fornecedor.get());
    }

    /**
     * OPERAÇÕES AVANÇADAS COM STREAMS
     * Similar às Collection pipelines do Laravel
     */
    public List<String> processarNomesProdutos(List<Product> produtos) {
        return produtos.stream() // Similar ao collect() do Laravel
                .filter(p -> p.getQuantity() > 0) // ->where('quantity', '>', 0)
                .map(Product::getName) // ->pluck('name')  
                .map(String::toUpperCase) // ->map(fn($name) => strtoupper($name))
                .sorted() // ->sort()
                .distinct() // ->unique()
                .collect(Collectors.toList()); // ->toArray()
    }
}