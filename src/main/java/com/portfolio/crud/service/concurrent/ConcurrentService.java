package com.portfolio.crud.service.concurrent;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import org.springframework.stereotype.Service;

import com.portfolio.crud.model.Product;

/**
 * Multithreading e Concorrência em Java
 * Paralelo Laravel: Jobs, Queue, Horizon
 * 
 * Thread = Processo assíncrono (similar ao Queue Job do Laravel)
 * Synchronized = Lock de banco de dados
 * Concurrent Collections = Cache thread-safe
 */
@Service
public class ConcurrentService {

    private final AtomicInteger contador = new AtomicInteger(0);
    private final ReentrantLock lock = new ReentrantLock();
    private final ReadWriteLock readWriteLock = new ReentrantReadWriteLock();
    
    // Collections thread-safe (similar ao Cache do Laravel)
    private final ConcurrentHashMap<String, Product> cacheProducts = new ConcurrentHashMap<>();
    private final BlockingQueue<String> filaProcessamento = new LinkedBlockingQueue<>();

    /**
     * SYNCHRONIZED METHODS
     * Similar ao DB::transaction() do Laravel
     */
    public synchronized void incrementarContadorSincronizado() {
        // Método sincronizado - apenas uma thread por vez
        // Similar ao file locking no Laravel
        contador.incrementAndGet();
        System.out.println("Contador: " + contador.get());
    }

    /**
     * SYNCHRONIZED BLOCKS
     * Controle mais granular de sincronização
     */
    public void exemploSynchronizedBlock() {
        synchronized (this) {
            // Bloco sincronizado
            // Similar ao Cache::lock() do Laravel
            String threadName = Thread.currentThread().getName();
            System.out.println("Thread " + threadName + " acessando recurso compartilhado");
            
            try {
                Thread.sleep(1000); // Simula trabalho
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * REENTRANT LOCK - Lock explícito
     * Similar ao advisory locks do PostgreSQL
     */
    public void exemploReentrantLock() {
        lock.lock(); // Adquire o lock
        try {
            // Código thread-safe
            System.out.println("Executando com ReentrantLock");
            
            // Simula processamento
            Thread.sleep(500);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            lock.unlock(); // SEMPRE libere o lock no finally
        }
    }

    /**
     * READ-WRITE LOCK
     * Otimização para operações de leitura/escrita
     * Similar ao Cache com read/write separation
     */
    private final Map<String, Product> produtos = new HashMap<>();
    
    public Product lerProduto(String id) {
        readWriteLock.readLock().lock(); // Multiple readers permitidos
        try {
            return produtos.get(id);
        } finally {
            readWriteLock.readLock().unlock();
        }
    }
    
    public void escreverProduto(String id, Product produto) {
        readWriteLock.writeLock().lock(); // Exclusive writer
        try {
            produtos.put(id, produto);
        } finally {
            readWriteLock.writeLock().unlock();
        }
    }

    /**
     * THREAD POOL EXECUTOR
     * Similar ao Queue Worker do Laravel
     */
    private final ExecutorService threadPool = Executors.newFixedThreadPool(4);
    
    public CompletableFuture<String> processarProdutoAssincrono(Product produto) {
        return CompletableFuture.supplyAsync(() -> {
            // Simula processamento pesado
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Processamento interrompido");
            }
            
            return "Produto processado: " + produto.getName();
        }, threadPool);
    }

    /**
     * COMPLETABLE FUTURE - Programação assíncrona
     * Similar ao Promise/async-await do JavaScript (Laravel usa isso no frontend)
     */
    public CompletableFuture<List<String>> processarMultiplosProdutos(List<Product> produtos) {
        // Processa múltiplos produtos em paralelo
        List<CompletableFuture<String>> futures = produtos.stream()
            .map(this::processarProdutoAssincrono)
            .toList();
            
        // Aguarda todos completarem
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
            .thenApply(v -> futures.stream()
                .map(CompletableFuture::join)
                .toList()
            );
    }

    /**
     * PRODUCER-CONSUMER PATTERN
     * Similar ao Queue system do Laravel
     */
    public void adicionarTarefa(String tarefa) {
        // Producer - adiciona tarefas à fila
        try {
            filaProcessamento.put(tarefa); // Bloqueia se a fila estiver cheia
            System.out.println("Tarefa adicionada: " + tarefa);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    public void processarTarefas() {
        // Consumer - processa tarefas da fila
        new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    String tarefa = filaProcessamento.take(); // Bloqueia até ter tarefa
                    System.out.println("Processando tarefa: " + tarefa);
                    
                    // Simula processamento
                    Thread.sleep(1000);
                    
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }).start();
    }

    /**
     * DEADLOCK PREVENTION
     * Como evitar deadlocks (problema comum em concorrência)
     */
    private final Object lock1 = new Object();
    private final Object lock2 = new Object();
    
    public void metodoComDeadlock1() {
        synchronized (lock1) {
            System.out.println("Thread 1: Tenho lock1");
            
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            synchronized (lock2) { // Pode causar deadlock
                System.out.println("Thread 1: Tenho ambos os locks");
            }
        }
    }
    
    public void metodoComDeadlock2() {
        synchronized (lock2) {
            System.out.println("Thread 2: Tenho lock2");
            
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            synchronized (lock1) { // Pode causar deadlock
                System.out.println("Thread 2: Tenho ambos os locks");
            }
        }
    }
    
    // SOLUÇÃO: Sempre adquirir locks na mesma ordem
    public void metodoSemDeadlock() {
        synchronized (lock1) { // Sempre lock1 primeiro
            synchronized (lock2) { // Depois lock2
                System.out.println("Sem deadlock: tenho ambos os locks");
            }
        }
    }

    /**
     * CONCURRENT COLLECTIONS
     * Collections thread-safe (similar ao Cache do Laravel)
     */
    public void exemploConcurrentCollections() {
        // ConcurrentHashMap - HashMap thread-safe
        ConcurrentHashMap<String, Integer> mapaConcorrente = new ConcurrentHashMap<>();
        mapaConcorrente.put("chave1", 1);
        mapaConcorrente.compute("chave1", (k, v) -> v == null ? 1 : v + 1); // Operação atômica
        
        // CopyOnWriteArrayList - Lista thread-safe (boa para mais leituras que escritas)
        CopyOnWriteArrayList<String> listaConcorrente = new CopyOnWriteArrayList<>();
        listaConcorrente.add("item1");
        
        // BlockingQueue - Fila thread-safe
        BlockingQueue<Product> filaProdutos = new ArrayBlockingQueue<>(100);
        try {
            filaProdutos.put(new Product()); // Bloqueia se cheia
            Product produto = filaProdutos.take(); // Bloqueia se vazia
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * ATOMIC OPERATIONS
     * Operações atômicas (indivisíveis)
     */
    private final AtomicInteger contadorAtomic = new AtomicInteger(0);
    
    public void exemploAtomicOperations() {
        // Operações atômicas - thread-safe sem synchronized
        int valorAtual = contadorAtomic.get();
        int novoValor = contadorAtomic.incrementAndGet();
        boolean alterado = contadorAtomic.compareAndSet(valorAtual, valorAtual + 10);
        
        // AtomicReference para objetos
        AtomicReference<Product> produtoAtomic = new AtomicReference<>();
        Product novoProduto = new Product();
        produtoAtomic.set(novoProduto);
        produtoAtomic.compareAndSet(novoProduto, new Product());
    }

    /**
     * SCHEDULED EXECUTOR - Tarefas agendadas
     * Similar ao Schedule do Laravel
     */
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
    
    public void agendarTarefas() {
        // Executar uma vez após 5 segundos
        scheduler.schedule(() -> {
            System.out.println("Tarefa executada após 5 segundos");
        }, 5, TimeUnit.SECONDS);
        
        // Executar a cada 10 segundos (similar ao cron job)
        scheduler.scheduleAtFixedRate(() -> {
            System.out.println("Tarefa recorrente: " + new Date());
        }, 0, 10, TimeUnit.SECONDS);
    }

    /**
     * CLEANUP RESOURCES
     * Importante para evitar memory leaks
     */
    public void shutdown() {
        threadPool.shutdown();
        scheduler.shutdown();
        
        try {
            if (!threadPool.awaitTermination(60, TimeUnit.SECONDS)) {
                threadPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            threadPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}