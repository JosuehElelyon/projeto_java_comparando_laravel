package com.portfolio.crud.service.generics;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

/**
 * Demonstração de Generics em Java
 * Paralelo com Laravel: Collections com tipagem segura
 * 
 * Generics = Templates do C++ / Tipagem genérica
 * Laravel não tem tipagem estática, Java sim!
 */
@Service
public class GenericService {

    /**
     * GENERIC BÁSICO
     * Similar a Collection no Laravel, mas com tipagem segura
     */
    public <T> List<T> criarLista(T... elementos) {
        // Varargs (...) = argumentos variáveis
        // Similar ao func_get_args() do PHP
        return Arrays.asList(elementos);
    }

    /**
     * GENERIC COM BOUNDED WILDCARDS
     * Upper Bounded (? extends) = pode ler, não pode escrever
     * Lower Bounded (? super) = pode escrever, não pode ler
     */
    public <T extends Number> Double calcularMedia(List<T> numeros) {
        // ? extends Number = aceita Integer, Double, Float, etc
        // Similar ao type hinting do PHP 8: function calc(int|float $num)
        return numeros.stream()
                .mapToDouble(Number::doubleValue) // Method Reference
                .average()
                .orElse(0.0);
    }

    /**
     * WILDCARDS EM AÇÃO
     * Demonstra Upper vs Lower Bounded
     */
    public void exemploWildcards() {
        // Upper Bounded - LEITURA (Producer)
        List<? extends Number> numerosLeitura = Arrays.asList(1, 2.5, 3L);
        Number primeiro = numerosLeitura.get(0); // ✅ Pode ler
        // numerosLeitura.add(5); // ❌ Não pode adicionar
        
        // Lower Bounded - ESCRITA (Consumer)  
        List<? super Integer> numerosEscrita = new ArrayList<Number>();
        numerosEscrita.add(10); // ✅ Pode adicionar Integer
        numerosEscrita.add(20); // ✅ Pode adicionar Integer
        // Integer valor = numerosEscrita.get(0); // ❌ Não pode garantir o tipo
    }

    /**
     * GENERIC METHODS - Métodos genéricos
     * Similar aos helper methods do Laravel
     */
    public <T> Optional<T> buscarPrimeiro(List<T> lista, Predicate<T> condicao) {
        // Predicate = Interface Funcional (como Closure no Laravel)
        return lista.stream()
                .filter(condicao) // Lambda expression
                .findFirst();
    }

    /**
     * MULTIPLE TYPE PARAMETERS
     * Múltiplos parâmetros genéricos
     */
    public <K, V> Map<K, V> criarMapa(K chave, V valor) {
        Map<K, V> mapa = new HashMap<>();
        mapa.put(chave, valor);
        return mapa;
    }

    /**
     * GENERIC COM INTERFACE FUNCIONAL
     * Combina Generics + Lambdas + Method References
     */
    public <T, R> List<R> transformar(List<T> entrada, 
                                     java.util.function.Function<T, R> transformador) {
        // Function<T,R> = similar ao map() do Laravel
        return entrada.stream()
                .map(transformador) // Method Reference ou Lambda
                .collect(Collectors.toList());
    }

    /**
     * EXEMPLO PRÁTICO - Filtrar e transformar produtos
     * Demonstra uso real no CRUD
     */
    public <T> List<T> filtrarPorCategoria(List<T> itens, 
                                          java.util.function.Function<T, String> getCategoriaFn,
                                          String categoria) {
        return itens.stream()
                .filter(item -> getCategoriaFn.apply(item).equals(categoria))
                .collect(Collectors.toList());
    }
}