package com.portfolio.crud.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.portfolio.crud.service.UserService;

/**
 * Configuração de Segurança - Equivalente aos Middlewares do Laravel
 * 
 * Comparação Laravel vs Spring Boot:
 * 
 * Laravel web.php:
 * Route::get('/admin')->middleware('auth');
 * 
 * Spring Boot:
 * .requestMatchers("/admin/**").authenticated()
 * 
 * Laravel: Route::middleware(['auth', 'admin'])
 * Spring Boot: .requestMatchers("/admin/**").hasRole("ADMIN")
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // 🔐 Habilita @PreAuthorize nos controllers (Laravel: Gates e Policies)
public class SecurityConfig {
    
    @Autowired
    private UserService userService;
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authorize -> authorize
                // ═══════════════════════════════════════════════════════════════
                // ✅ ROTAS PÚBLICAS (não precisam de login)
                // ═══════════════════════════════════════════════════════════════
                .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                .requestMatchers("/uploads/**").permitAll() // 📸 UPLOAD de imagens dos produtos
                .requestMatchers("/api-tester.html").permitAll() // 🧪 Testador de APIs
                .requestMatchers("/auth/register").permitAll() // 🔥 GET e POST de registro
                .requestMatchers("/auth/login", "/auth/process-login").permitAll()
                .requestMatchers("/auth/forgot-password", "/auth/password-reset-process").permitAll()
                .requestMatchers("/auth/reset-password").permitAll() // Para exibir o formulário
                .requestMatchers("/api/users/check-email").permitAll() // 🔥 API para verificar email
                .requestMatchers("/api/public/**").permitAll() // 🌐 APIs PÚBLICAS (REST e GraphQL)
                .requestMatchers("/graphql").permitAll() // 🎯 GraphQL endpoint (use /api-tester.html)
                .requestMatchers("/auth/test-password").permitAll() // 🧪 ENDPOINT DE TESTE - REMOVER EM PRODUÇÃO
                
                // ═══════════════════════════════════════════════════════════════
                // 👑 ROTAS EXCLUSIVAS PARA ADMIN
                // ═══════════════════════════════════════════════════════════════
                // Laravel: Route::middleware(['auth', 'role:admin'])->group(...)
                .requestMatchers("/users/**").hasRole("ADMIN") // 👥 Gerenciar usuários
                
                // ═══════════════════════════════════════════════════════════════
                // 👔 ROTAS PARA ADMIN E GESTOR (podem deletar produtos)
                // ═══════════════════════════════════════════════════════════════
                // Laravel: Route::middleware(['auth', 'role:admin|gestor'])->group(...)
                .requestMatchers("/products/*/delete").hasAnyRole("ADMIN", "GESTOR")
                
                // ═══════════════════════════════════════════════════════════════
                // 🔒 ROTAS AUTENTICADAS (qualquer usuário logado)
                // ═══════════════════════════════════════════════════════════════
                // Laravel: Route::middleware('auth')->group(...)
                .requestMatchers("/products/**").authenticated() // Ver, criar, editar produtos
                .requestMatchers("/").authenticated() // Home
                
                // 🔒 Todas as outras rotas exigem autenticação
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/auth/login")           // Página de login customizada
                .loginProcessingUrl("/auth/process-login")   // URL que processa o form de login
                .defaultSuccessUrl("/", true) // Redirect para home após login (similar ao Laravel)
                .failureUrl("/auth/login?error=badcredentials") // 🎯 Erro específico para credenciais
                .usernameParameter("username")      // 📧 Nome do campo email (mesmo que seja email)
                .passwordParameter("password")      // 🔐 Nome do campo senha
                .permitAll()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.IF_REQUIRED)
                .maximumSessions(1)                 // 👤 Máximo 1 sessão por usuário
                .maxSessionsPreventsLogin(false)    // 🔄 Nova sessão remove a antiga
                .expiredUrl("/auth/login?expired=true") // ⏰ Sessão expirou
            )
            .logout(logout -> logout
                .logoutUrl("/auth/logout")          // URL de logout (similar ao Auth::logout())
                .logoutSuccessUrl("/auth/login?logout=true") // Redirect para login com mensagem de logout
                .invalidateHttpSession(true)        // Invalidar sessão
                .deleteCookies("JSESSIONID")       // Deletar cookies de sessão
                .clearAuthentication(true)          // Limpar autenticação
                .permitAll()
            )
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/h2-console/**") // Desabilitar CSRF para H2 console
                .ignoringRequestMatchers("/graphql") // 🎯 Desabilitar CSRF para GraphQL (não usa sessão)
            )
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.sameOrigin()) // Para H2 console funcionar
            );
            
        return http.build();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        // Equivalente ao Hash::make() do Laravel
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
    
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}