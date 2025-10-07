package com.portfolio.crud.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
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
public class SecurityConfig {
    
    @Autowired
    private UserService userService;
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authz -> authz
                // Rotas públicas (sem autenticação) - Similar às rotas sem middleware no Laravel
                .requestMatchers("/css/**", "/js/**", "/h2-console/**").permitAll()
                .requestMatchers("/auth/login", "/auth/register").permitAll()
                .requestMatchers("/products/api/**").permitAll() // API pública
                .requestMatchers("/test/**").permitAll() // Endpoints de teste
                
                // Rotas que precisam de autenticação - Similar ao middleware 'auth' do Laravel
                .requestMatchers("/", "/home").authenticated() // Home protegida por login
                .requestMatchers("/products/**").authenticated()
                .requestMatchers("/admin/**").hasRole("ADMIN") // Similar ao middleware 'admin'
                
                // Todas as outras rotas precisam de autenticação
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/auth/login")           // Página de login customizada
                .loginProcessingUrl("/auth/process-login")   // URL que processa o form de login
                .defaultSuccessUrl("/", true) // Redirect para home após login (similar ao Laravel)
                .failureUrl("/auth/login?error=true") // URL em caso de erro
                .permitAll()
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