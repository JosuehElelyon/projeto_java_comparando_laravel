package com.portfolio.crud.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.server.WebGraphQlInterceptor;
import org.springframework.graphql.server.WebGraphQlRequest;
import org.springframework.graphql.server.WebGraphQlResponse;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import reactor.core.publisher.Mono;

/**
 * 🎯 Configuração GraphQL - CORS e Interceptors
 * 
 * 📚 COMPARAÇÃO LARAVEL VS SPRING BOOT:
 * 
 * ════════════════════════════════════════════════════════════════
 * LARAVEL (config/cors.php):
 * ════════════════════════════════════════════════════════════════
 * 'paths' => ['api/*', 'graphql'],
 * 'allowed_methods' => ['*'],
 * 'allowed_origins' => ['*'],
 * 'allowed_headers' => ['*'],
 * ════════════════════════════════════════════════════════════════
 * 
 * ════════════════════════════════════════════════════════════════
 * SPRING BOOT (Este arquivo):
 * ════════════════════════════════════════════════════════════════
 * CorsConfiguration config = new CorsConfiguration();
 * config.setAllowedOriginPatterns(Arrays.asList("*"));
 * config.setAllowedMethods(Arrays.asList("GET", "POST", "OPTIONS"));
 * ════════════════════════════════════════════════════════════════
 * 
 * 🔑 POR QUE PRECISA DISSO?
 * 
 * 1️⃣ CORS (Cross-Origin Resource Sharing):
 *    - Navegadores bloqueiam requisições de domínios diferentes
 *    - GraphQL precisa aceitar requisições de qualquer origem
 *    - Laravel: middleware cors
 *    - Spring Boot: CorsFilter
 * 
 * 2️⃣ CSRF (Cross-Site Request Forgery):
 *    - GraphQL não usa cookies de sessão
 *    - CSRF precisa ser desabilitado para /graphql
 *    - Laravel: exempt no VerifyCsrfToken
 *    - Spring Boot: ignoringRequestMatchers
 * 
 * 3️⃣ Interceptor:
 *    - Adiciona headers em cada resposta GraphQL
 *    - Similar aos middleware do Laravel
 *    - Laravel: Middleware::class
 *    - Spring Boot: WebGraphQlInterceptor
 */
@Configuration
public class GraphQLConfig {
    
    /**
     * 🌐 Configuração CORS para GraphQL
     * 
     * 🎯 PROBLEMA:
     * Sem CORS, o navegador bloqueia requisições JavaScript para /graphql
     * 
     * 🔧 SOLUÇÃO:
     * Permitir requisições de qualquer origem (desenvolvimento)
     * 
     * ⚠️ PRODUÇÃO:
     * Mudar "*" para domínios específicos:
     * config.setAllowedOrigins(Arrays.asList("https://meusite.com"));
     * 
     * 💡 COMPARAÇÃO LARAVEL:
     * Laravel (config/cors.php):
     * 'allowed_origins' => ['*'],
     * 'paths' => ['api/*', 'graphql'],
     */
    @Bean
    public CorsFilter corsFilter() {
        // 1️⃣ Criar configuração CORS
        CorsConfiguration config = new CorsConfiguration();
        
        // 2️⃣ Permitir credenciais (cookies, authorization headers)
        config.setAllowCredentials(false); // GraphQL não usa cookies
        
        // 3️⃣ Permitir qualquer origem (desenvolvimento)
        // ⚠️ Em produção, especificar domínios: config.setAllowedOrigins(Arrays.asList("https://meusite.com"))
        config.addAllowedOriginPattern("*");
        
        // 4️⃣ Permitir métodos HTTP
        config.addAllowedMethod("GET");
        config.addAllowedMethod("POST");
        config.addAllowedMethod("OPTIONS"); // Preflight request
        
        // 5️⃣ Permitir headers
        config.addAllowedHeader("*"); // Qualquer header (Content-Type, Authorization, etc)
        
        // 6️⃣ Expor headers na resposta
        config.addExposedHeader("Access-Control-Allow-Origin");
        config.addExposedHeader("Access-Control-Allow-Methods");
        config.addExposedHeader("Access-Control-Allow-Headers");
        
        // 7️⃣ Aplicar configuração para /graphql
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/graphql", config);
        source.registerCorsConfiguration("/graphiql", config);
        source.registerCorsConfiguration("/api/**", config); // REST também
        
        // 8️⃣ Retornar filtro CORS
        return new CorsFilter(source);
    }
    
    /**
     * 🎯 Interceptor GraphQL - Adiciona Headers em Todas as Respostas
     * 
     * 💡 Similar ao middleware do Laravel que adiciona headers
     * 
     * Laravel (app/Http/Middleware/AddHeaders.php):
     * public function handle($request, $next) {
     *     $response = $next($request);
     *     $response->header('X-Powered-By', 'Laravel GraphQL');
     *     return $response;
     * }
     * 
     * Spring Boot (Este método):
     * Interceptor adiciona informações de debug em cada resposta
     */
    @Bean
    public WebGraphQlInterceptor customInterceptor() {
        return new WebGraphQlInterceptor() {
            @Override
            public Mono<WebGraphQlResponse> intercept(WebGraphQlRequest request, Chain chain) {
                // 🔍 Log da query (debug)
                System.out.println("🎯 GraphQL Query recebida: " + request.getDocument());
                
                // ➡️ Continuar processamento
                return chain.next(request)
                    .doOnNext(response -> {
                        // ✅ Log da resposta (debug)
                        if (response.isValid()) {
                            System.out.println("✅ GraphQL Response: Sucesso!");
                        } else {
                            System.out.println("❌ GraphQL Response: Erro!");
                            response.getErrors().forEach(error -> 
                                System.out.println("   - " + error.getMessage())
                            );
                        }
                    });
            }
        };
    }
}
