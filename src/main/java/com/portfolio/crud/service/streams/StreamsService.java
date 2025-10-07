package com.portfolio.crud.service.streams;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.UUID;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.portfolio.crud.model.Product;

/**
 * Streams em Java - Processamento funcional de dados
 * Paralelo Laravel: Collection pipeline methods
 * 
 * Stream = Laravel Collection pipeline
 * Parallel Stream = Processamento assíncrono (similar ao Queue do Laravel)
 */
@Service
public class StreamsService {

    /**
     * STREAMS BÁSICOS
     * Similar ao collection pipeline do Laravel
     */
    public List<String> exemploStreamsBasicos(List<Product> produtos) {
        return produtos.stream() // collect($products) no Laravel
            .filter(p -> p.getQuantity() > 0) // ->where('quantity', '>', 0)
            .map(Product::getName) // ->pluck('name')
            .map(String::toUpperCase) // ->map(fn($name) => strtoupper($name))
            .sorted() // ->sort()
            .distinct() // ->unique()
            .limit(10) // ->take(10)
            .collect(Collectors.toList()); // ->toArray()
    }

    /**
     * OPERAÇÕES DE REDUÇÃO
     * Similar ao reduce() do Laravel
     */
    public OptionalDouble calcularPrecoMedio(List<Product> produtos) {
        return produtos.stream()
            .filter(p -> p.getPrice() != null)
            .mapToDouble(Product::getPrice) // Converte para DoubleStream
            .average(); // Similar ao avg() do Laravel
    }
    
    public double calcularValorTotalEstoque(List<Product> produtos) {
        return produtos.stream()
            .filter(p -> p.getPrice() != null && p.getQuantity() != null)
            .mapToDouble(p -> p.getPrice() * p.getQuantity())
            .sum(); // Similar ao sum() do Laravel
    }

    /**
     * AGRUPAMENTO E PARTICIONAMENTO
     * Similar ao groupBy() do Laravel
     */
    public Map<String, List<Product>> agruparPorCategoria(List<Product> produtos) {
        // Laravel: $products->groupBy('category')
        return produtos.stream()
            .collect(Collectors.groupingBy(Product::getCategory));
    }
    
    public Map<String, Long> contarPorCategoria(List<Product> produtos) {
        // Laravel: $products->groupBy('category')->map->count()
        return produtos.stream()
            .collect(Collectors.groupingBy(
                Product::getCategory,
                Collectors.counting()
            ));
    }
    
    public Map<Boolean, List<Product>> particionarPorEstoque(List<Product> produtos) {
        // Laravel: $products->partition(fn($p) => $p->quantity > 0)
        return produtos.stream()
            .collect(Collectors.partitioningBy(p -> p.getQuantity() > 0));
    }

    /**
     * STREAMS PARALELAS
     * Similar ao processamento assíncrono do Laravel (Jobs/Queue)
     */
    public List<String> processamentoParalelo(List<Product> produtos) {
        return produtos.parallelStream() // Processamento paralelo automático
            .filter(p -> p.getName() != null)
            .map(p -> processarNomePesado(p.getName())) // Operação custosa
            .collect(Collectors.toList());
    }
    
    // Simula processamento pesado
    private String processarNomePesado(String nome) {
        try {
            Thread.sleep(10); // Simula operação demorada
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return nome.toUpperCase();
    }
    
    /**
     * CONTROLE DE PARALELISMO
     * Similar ao controle de workers no Laravel Queue
     */
    public List<String> processamentoComThreadsCustomizadas(List<Product> produtos) {
        ForkJoinPool customThreadPool = new ForkJoinPool(4); // 4 threads
        try {
            return customThreadPool.submit(() ->
                produtos.parallelStream()
                    .map(p -> processarNomePesado(p.getName()))
                    .collect(Collectors.toList())
            ).get();
        } catch (Exception e) {
            throw new RuntimeException("Erro no processamento paralelo", e);
        } finally {
            customThreadPool.shutdown();
        }
    }

    /**
     * STREAMS INFINITAS
     * Conceito único do Java (sem equivalente direto no Laravel)
     */
    public List<Integer> exemploStreamsInfinitas() {
        // Stream infinita de números
        return Stream.iterate(1, n -> n + 1) // 1, 2, 3, 4, ...
            .filter(n -> n % 2 == 0) // Apenas pares
            .limit(10) // Primeiros 10
            .collect(Collectors.toList());
    }
    
    public List<String> gerarCodigosProdutos(int quantidade) {
        return Stream.generate(() -> "PROD-" + UUID.randomUUID().toString())
            .limit(quantidade)
            .collect(Collectors.toList());
    }

    /**
     * FLAT MAP - Achatamento de streams
     * Similar ao flatten() do Laravel
     */
    public List<String> exemploFlatMap(List<Product> produtos) {
        return produtos.stream()
            .map(p -> Arrays.asList(p.getName(), p.getCategory())) // Stream<List<String>>
            .flatMap(List::stream) // Achata para Stream<String>
            .distinct()
            .collect(Collectors.toList());
    }

    /**
     * OPERAÇÕES TERMINAIS AVANÇADAS
     * Similar aos collection methods do Laravel
     */
    public void exemploOperacoesTerminais(List<Product> produtos) {
        // findFirst() - similar ao first() do Laravel
        Optional<Product> primeiro = produtos.stream()
            .filter(p -> p.getQuantity() > 0)
            .findFirst();
            
        // anyMatch() - similar ao contains() do Laravel
        boolean temEletronicos = produtos.stream()
            .anyMatch(p -> "Eletrônicos".equals(p.getCategory()));
            
        // allMatch() - similar ao every() do Laravel
        boolean todosTemNome = produtos.stream()
            .allMatch(p -> p.getName() != null);
            
        // noneMatch() - operação única do Java
        boolean nenhumSemPreco = produtos.stream()
            .noneMatch(p -> p.getPrice() == null);
    }

    /**
     * COLETA PERSONALIZADA
     * Similar aos macros do Laravel Collection
     */
    public String criarRelatorioPersonalizado(List<Product> produtos) {
        return produtos.stream()
            .collect(Collector.of(
                StringBuilder::new, // Supplier
                (sb, p) -> sb.append(p.getName()).append("; "), // Accumulator
                StringBuilder::append, // Combiner (para parallel)
                StringBuilder::toString // Finisher
            ));
    }

    /**
     * PIPELINE COMPLEXO - Exemplo real do CRUD
     * Demonstra múltiplas operações encadeadas
     */
    public Map<String, BigDecimal> relatorioVendasPorCategoria(List<Product> produtos) {
        return produtos.stream()
            // Filtrar produtos válidos
            .filter(p -> p.getPrice() != null && p.getQuantity() != null)
            .filter(p -> p.getQuantity() > 0)
            
            // Agrupar por categoria
            .collect(Collectors.groupingBy(
                Product::getCategory,
                
                // Para cada grupo, calcular valor total
                Collectors.reducing(
                    BigDecimal.ZERO,
                    p -> BigDecimal.valueOf(p.getPrice() * p.getQuantity()),
                    BigDecimal::add
                )
            ));
    }

    /**
     * DEBUGGING DE STREAMS
     * Como debuggar pipelines complexos
     */
    public List<Product> exemploDebugStreams(List<Product> produtos) {
        return produtos.stream()
            .filter(p -> p.getQuantity() > 0)
            .peek(p -> System.out.println("Após filtro de quantidade: " + p.getName()))
            .filter(p -> p.getPrice() > 100)
            .peek(p -> System.out.println("Após filtro de preço: " + p.getName()))
            .sorted(Comparator.comparing(Product::getName))
            .peek(p -> System.out.println("Após ordenação: " + p.getName()))
            .collect(Collectors.toList());
    }
}