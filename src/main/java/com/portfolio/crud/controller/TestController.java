package com.portfolio.crud.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.portfolio.crud.model.User;
import com.portfolio.crud.repository.UserRepository;

/**
 * Controller para testes de autenticação e debug
 */
@RestController
@RequestMapping("/test")
public class TestController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * Endpoint para testar se o usuário está autenticado
     */
    @GetMapping("/auth")
    public Map<String, Object> testAuth() {
        Map<String, Object> response = new HashMap<>();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        response.put("authenticated", auth != null && auth.isAuthenticated());
        response.put("principal", auth != null ? auth.getPrincipal().toString() : "null");
        response.put("authorities", auth != null ? auth.getAuthorities() : "null");
        
        return response;
    }
    
    /**
     * Endpoint para listar usuários do banco
     */
    @GetMapping("/users")
    public Map<String, Object> listUsers() {
        Map<String, Object> response = new HashMap<>();
        
        response.put("totalUsers", userRepository.count());
        response.put("users", userRepository.findAll().stream()
            .map(user -> Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "email", user.getEmail(),
                "role", user.getRole(),
                "passwordLength", user.getPassword().length()
            ))
            .toList());
        
        return response;
    }
    
    /**
     * Endpoint para testar validação de senha
     */
    @GetMapping("/validate-password")
    public Map<String, Object> validatePassword(@RequestParam String email, @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();
        
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            boolean matches = passwordEncoder.matches(password, user.getPassword());
            
            response.put("userFound", true);
            response.put("passwordMatches", matches);
            response.put("userRole", user.getRole());
            response.put("encodedPassword", user.getPassword().substring(0, 20) + "...");
        } else {
            response.put("userFound", false);
        }
        
        return response;
    }
    
    /**
     * Endpoint para verificar configuração do BCrypt
     */
    @GetMapping("/bcrypt-test")
    public Map<String, Object> bcryptTest(@RequestParam(defaultValue = "123456") String password) {
        Map<String, Object> response = new HashMap<>();
        
        String encoded = passwordEncoder.encode(password);
        boolean matches = passwordEncoder.matches(password, encoded);
        
        response.put("originalPassword", password);
        response.put("encodedPassword", encoded);
        response.put("matches", matches);
        
        return response;
    }
    
    /**
     * Endpoint para testar login programático (GET)
     */
    @GetMapping("/test-login")
    public Map<String, Object> testLoginGet(@RequestParam String email, @RequestParam String password) {
        return testLogin(email, password);
    }

    /**
     * Endpoint para testar login programático (POST)
     */
    @PostMapping("/test-login")
    public Map<String, Object> testLogin(@RequestParam String email, @RequestParam String password) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Buscar usuário
            Optional<User> userOpt = userRepository.findByEmail(email);
            if (!userOpt.isPresent()) {
                result.put("success", false);
                result.put("error", "Usuário não encontrado");
                return result;
            }
            
            User user = userOpt.get();
            
            // Verificar senha
            boolean passwordMatches = passwordEncoder.matches(password, user.getPassword());
            
            result.put("success", true);
            result.put("email", email);
            result.put("passwordProvided", password);
            result.put("passwordMatches", passwordMatches);
            result.put("userExists", true);
            result.put("userRole", user.getRole().toString());
            result.put("storedHash", user.getPassword().substring(0, 30) + "...");
            
            if (passwordMatches) {
                result.put("loginStatus", "✅ CREDENCIAIS VÁLIDAS - LOGIN FUNCIONARIA");
            } else {
                result.put("loginStatus", "❌ SENHA INCORRETA");
            }
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("loginStatus", "❌ ERRO NO SISTEMA");
        }
        
        return result;
    }

    /**
     * Endpoint completo de diagnóstico do sistema de login
     */
    @GetMapping("/system-status")
    public Map<String, Object> getSystemStatus() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Informações de autenticação atual
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Map<String, Object> authInfo = new HashMap<>();
            authInfo.put("isAuthenticated", auth != null && auth.isAuthenticated());
            authInfo.put("principal", auth != null ? auth.getName() : "anonymous");
            authInfo.put("authorities", auth != null ? auth.getAuthorities().toString() : "none");
            
            // Informações dos usuários cadastrados
            List<User> users = userRepository.findAll();
            List<Map<String, Object>> usersList = new ArrayList<>();
            for (User user : users) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", user.getId());
                userInfo.put("email", user.getEmail());
                userInfo.put("name", user.getName());
                userInfo.put("role", user.getRole());
                userInfo.put("passwordHash", user.getPassword().substring(0, 20) + "...");
                usersList.add(userInfo);
            }
            
            Map<String, Object> usersInfo = new HashMap<>();
            usersInfo.put("totalUsers", users.size());
            usersInfo.put("users", usersList);
            
            // Teste de validação de senha para usuário admin
            Optional<User> adminUser = userRepository.findByEmail("admin@example.com");
            Map<String, Object> passwordTest = new HashMap<>();
            if (adminUser.isPresent()) {
                boolean passwordValid = passwordEncoder.matches("admin123", adminUser.get().getPassword());
                passwordTest.put("adminUserExists", true);
                passwordTest.put("passwordValid", passwordValid);
                passwordTest.put("adminEmail", adminUser.get().getEmail());
                passwordTest.put("expectedPassword", "admin123");
            } else {
                passwordTest.put("adminUserExists", false);
            }
            
            // Informações do sistema
            Map<String, Object> systemInfo = new HashMap<>();
            systemInfo.put("passwordEncoderType", passwordEncoder.getClass().getSimpleName());
            systemInfo.put("timestamp", LocalDateTime.now().toString());
            systemInfo.put("javaVersion", System.getProperty("java.version"));
            systemInfo.put("springBootVersion", "3.2.0");
            
            result.put("success", true);
            result.put("authentication", authInfo);
            result.put("users", usersInfo);
            result.put("passwordValidation", passwordTest);
            result.put("system", systemInfo);
            result.put("loginSystemStatus", passwordTest.get("passwordValid").equals(true) ? "✅ FUNCIONANDO" : "❌ PROBLEMA DETECTADO");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("loginSystemStatus", "❌ ERRO NO SISTEMA");
        }
        
        return result;
    }
    
    @GetMapping("/generate-passwords")
    @ResponseBody
    public Map<String, Object> generatePasswords() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String admin123 = passwordEncoder.encode("admin123");
            String user123 = passwordEncoder.encode("user123");
            
            result.put("success", true);
            result.put("admin123", admin123);
            result.put("user123", user123);
            result.put("message", "Senhas geradas com sucesso!");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        
        return result;
    }
}