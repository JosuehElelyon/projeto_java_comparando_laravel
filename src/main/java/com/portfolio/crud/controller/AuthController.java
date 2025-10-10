package com.portfolio.crud.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.portfolio.crud.enums.Role;
import com.portfolio.crud.model.User;
import com.portfolio.crud.repository.UserRepository;

import jakarta.validation.Valid;

/**
 * Controller de Autenticação - Equivalente ao AuthController do Laravel
 * 
 * Comparação Laravel vs Spring Boot:
 * 
 * Laravel: Auth::attempt(['email' => $email, 'password' => $password])
 * Spring Boot: Spring Security gerencia automaticamente
 * 
 * Laravel: Auth::user()
 * Spring Boot: SecurityContextHolder.getContext().getAuthentication()
 * 
 * Laravel: Auth::check()
 * Spring Boot: authentication.isAuthenticated()
 */
@Controller
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * Mostrar formulário de login
     * Equivale ao método showLoginForm() do Laravel
     */
    @GetMapping("/login")
    public String showLoginForm(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            @RequestParam(value = "expired", required = false) String expired,
            @RequestParam(value = "disabled", required = false) String disabled,
            Model model) {
        
        System.out.println("🔍 AuthController.showLoginForm() chamado - Error: " + error + ", Logout: " + logout);
        
        // 🎨 MENSAGENS PERSONALIZADAS BASEADAS NO TIPO DE ERRO
        if (error != null) {
            String errorMessage = determineErrorMessage(error);
            model.addAttribute("loginError", errorMessage);
            System.out.println("❌ Erro de login: " + errorMessage);
        }
        
        if (logout != null) {
            model.addAttribute("logoutSuccess", "Sua sessão foi encerrada com segurança. Volte sempre!");
            System.out.println("✅ Logout realizado com sucesso");
        }
        
        if (expired != null) {
            model.addAttribute("loginError", "Sua sessão expirou por inatividade. Por favor, faça login novamente.");
        }
        
        if (disabled != null) {
            model.addAttribute("loginError", "Sua conta está temporariamente desabilitada. Entre em contato com o suporte.");
        }
        
        return "auth/login"; // 📄 Exibe a página de login
    }
    
    /**
     * 🎯 Determina mensagem de erro personalizada baseada no contexto
     * Método privado para organizar as mensagens de erro
     */
    private String determineErrorMessage(String errorType) {
        // 📊 Diferentes tipos de erro podem ter mensagens específicas
        return switch (errorType.toLowerCase()) {
            case "badcredentials", "true" -> 
                "Credenciais incorretas. Verifique seu email e senha e tente novamente.";
            case "usernamenotfound" -> 
                "Email não encontrado em nosso sistema. Verifique se digitou corretamente.";
            case "accountexpired" -> 
                "Sua conta expirou. Entre em contato com o administrador.";
            case "accountlocked" -> 
                "Conta temporariamente bloqueada por tentativas excessivas. Tente novamente em alguns minutos.";
            case "credentialsexpired" -> 
                "Sua senha expirou. É necessário redefinir sua senha.";
            default -> 
                "Falha na autenticação. Verifique suas credenciais e tente novamente.";
        };
    }
    
    /**
     * Mostrar formulário de registro
     * Equivale ao método showRegistrationForm() do Laravel
     */
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }
    
    /**
     * Processar registro de usuário
     * Equivale ao método register() do Laravel
     * 
     * ⚠️ REGRA DE NEGÓCIO: Todos os usuários registrados pela tela de login
     * recebem automaticamente a role FUNCIONARIO (perfil básico)
     * 
     * Comparação Laravel:
     * $user->assignRole('funcionario');
     */
    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute User user,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        
        // Validação - similar ao Laravel Request Validation
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        
        // Verificar se email já existe
        if (userRepository.existsByEmail(user.getEmail())) {
            bindingResult.rejectValue("email", "duplicate", "Este email já está cadastrado");
            return "auth/register";
        }
        
        try {
            // Criptografar senha - equivale ao Hash::make() do Laravel
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            
            // 🔒 DEFINIR ROLE AUTOMATICAMENTE COMO FUNCIONARIO
            // Usuários que se cadastram pela tela recebem o perfil básico
            // Similar ao Laravel: $user->assignRole('funcionario')
            user.setRole(Role.FUNCIONARIO);
            
            // Salvar usuário
            userRepository.save(user);
            
            redirectAttributes.addFlashAttribute("success", "Usuário cadastrado com sucesso! Faça o login.");
            return "redirect:/auth/login";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao cadastrar usuário: " + e.getMessage());
            return "redirect:/auth/register";
        }
    }
    
    /**
     * Obter usuário atual - Equivale ao Auth::user() do Laravel
     */
    public static User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.isAuthenticated() 
            && !"anonymousUser".equals(authentication.getPrincipal())) {
            return (User) authentication.getPrincipal();
        }
        
        return null;
    }
    
    /**
     * Verificar se usuário está logado - Equivale ao Auth::check() do Laravel
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated() 
               && !"anonymousUser".equals(authentication.getPrincipal());
    }
    
    /**
     * Obter ID do usuário atual - Equivale ao Auth::id() do Laravel
     */
    public static Long getCurrentUserId() {
        User user = getCurrentUser();
        return user != null ? user.getId() : null;
    }
}