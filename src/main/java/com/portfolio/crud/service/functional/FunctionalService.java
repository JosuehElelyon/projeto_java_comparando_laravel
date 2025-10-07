package com.portfolio.crud.service.functional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.portfolio.crud.model.Product;

/**
 * Interfaces Funcionais e Lambdas em Java
 * Paralelo Laravel: Closures e Arrow Functions
 * 
 * Lambda = Closure do PHP/Laravel
 * Method Reference = Callable do PHP
 */
@Service
public class FunctionalService {

    /**
     * INTERFACES FUNCIONAIS BÁSICAS
     * Paralelo Laravel: use($variavel) closures
     */
    public void exemploInterfacesFuncionais() {
        
        // Predicate<T> - função que retorna boolean
        // Similar ao where() do Laravel Collection
        Predicate<Product> produtoCaregoria = product -> 
            product.getCategory().equals("Eletrônicos");
            
        // Function<T,R> - função que transforma T em R  
        // Similar ao map() do Laravel Collection
        Function<Product, String> getNome = Product::getName; // Method Reference
        Function<Product, String> getNomeLambda = product -> product.getName(); // Lambda
        
        // Consumer<T> - função que consome T (void)
        // Similar ao each() do Laravel Collection  
        Consumer<Product> imprimirNome = product -> 
            System.out.println("Produto: " + product.getName());
            
        // Supplier<T> - função que fornece T (sem parâmetros)
        // Similar ao factory() do Laravel
        Supplier<Product> criarProduto = () -> {
            Product product = new Product();
            product.setName("Produto Padrão");
            return product;
        };
        
        // BinaryOperator<T> - função que combina dois T em T
        // Similar ao reduce() do Laravel Collection
        BinaryOperator<Integer> somar = (a, b) -> a + b;
        BinaryOperator<Integer> somarMethodRef = Integer::sum; // Method Reference
    }

    /**
     * LAMBDAS EM AÇÃO - Processamento de Produtos
     * Demonstra uso real no CRUD
     */
    public List<Product> filtrarETransformar(List<Product> produtos) {
        return produtos.stream()
            // Lambda simples - como closure no Laravel
            .filter(produto -> produto.getQuantity() > 0)
            
            // Lambda com múltiplas linhas
            .filter(produto -> {
                boolean temNome = produto.getName() != null;
                boolean temCategoria = produto.getCategory() != null;
                return temNome && temCategoria;
            })
            
            // Method Reference - mais conciso
            .sorted(Comparator.comparing(Product::getName))
            
            .collect(Collectors.toList());
    }

    /**
     * METHOD REFERENCES - Diferentes tipos
     * Paralelo Laravel: callable strings e array callables
     */
    public void exemploMethodReferences() {
        List<String> nomes = Arrays.asList("joão", "maria", "carlos");
        
        // Static Method Reference - Class::staticMethod
        nomes.stream()
            .map(String::toUpperCase) // String.toUpperCase()
            .collect(Collectors.toList());
            
        // Instance Method Reference - object::instanceMethod
        String prefixo = "Sr. ";
        Function<String, String> addPrefixo = prefixo::concat;
        
        // Constructor Reference - Class::new
        Supplier<ArrayList<String>> criarLista = ArrayList::new;
        Function<String, StringBuilder> criarStringBuilder = StringBuilder::new;
    }

    /**
     * CLOSURES COM VARIÁVEIS CAPTURADAS
     * Similar ao use($variavel) do Laravel
     */
    public Predicate<Product> criarFiltroPorPreco(double precoMinimo, double precoMaximo) {
        // Variáveis são "capturadas" pela lambda (effectively final)
        return produto -> {
            double preco = produto.getPrice();
            return preco >= precoMinimo && preco <= precoMaximo;
        };
    }

    /**
     * COMPOSIÇÃO DE FUNÇÕES
     * Similar ao pipeline do Laravel
     */
    public Function<Product, String> criarProcessadorNome() {
        Function<Product, String> getNome = Product::getName;
        Function<String, String> toUpperCase = String::toUpperCase;
        Function<String, String> addPrefixo = nome -> "PRODUTO: " + nome;
        
        // Composição de funções - similar ao pipe() do Laravel
        return getNome.andThen(toUpperCase).andThen(addPrefixo);
    }

    /**
     * INTERFACE FUNCIONAL CUSTOMIZADA
     * Similar a criar closures personalizados no Laravel
     */
    @FunctionalInterface
    public interface ProductValidator {
        boolean isValid(Product product, ValidationContext context);
        
        // Default method (similar aos traits do PHP)
        default ProductValidator and(ProductValidator other) {
            return (product, context) -> 
                this.isValid(product, context) && other.isValid(product, context);
        }
    }
    
    public static class ValidationContext {
        private boolean strict = false;
        // ... outros campos de contexto
        
        public boolean isStrict() { return strict; }
        public void setStrict(boolean strict) { this.strict = strict; }
    }

    /**
     * USO PRÁTICO - Validação de Produtos
     * Demonstra composição de validadores
     */
    public List<Product> validarProdutos(List<Product> produtos) {
        // Validadores componíveis
        ProductValidator nomeValido = (product, ctx) -> 
            product.getName() != null && !product.getName().trim().isEmpty();
            
        ProductValidator precoValido = (product, ctx) -> 
            product.getPrice() != null && product.getPrice() > 0;
            
        ProductValidator quantidadeValida = (product, ctx) ->
            product.getQuantity() != null && product.getQuantity() >= 0;
        
        // Combinar validadores
        ProductValidator validadorCompleto = nomeValido
            .and(precoValido)
            .and(quantidadeValida);
            
        ValidationContext contexto = new ValidationContext();
        
        return produtos.stream()
            .filter(produto -> validadorCompleto.isValid(produto, contexto))
            .collect(Collectors.toList());
    }

    /**
     * CURRYING - Aplicação parcial de funções
     * Similar aos higher-order functions do Laravel
     */
    public Function<Double, Function<Integer, Product>> criarProdutoFactory() {
        return preco -> quantidade -> {
            Product product = new Product();
            product.setPrice(preco);
            product.setQuantity(quantidade);
            return product;
        };
    }
    
    // Uso do currying
    public Product usarCurrying() {
        Function<Double, Function<Integer, Product>> factory = criarProdutoFactory();
        Function<Integer, Product> factoryComPreco = factory.apply(99.99);
        return factoryComPreco.apply(10);
    }
}