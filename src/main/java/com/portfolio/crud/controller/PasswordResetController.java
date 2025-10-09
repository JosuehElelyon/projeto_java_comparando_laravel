package com.portfolio.crud.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.portfolio.crud.model.User;
import com.portfolio.crud.repository.UserRepository;
import com.portfolio.crud.service.EmailService;

/**
 * 🔐 Controller para Reset de Senha via Email
 * 
 * Equivalente Laravel:
 * Route::post('/password/email', [ForgotPasswordController::class, 'sendResetLinkEmail']);
 * Route::get('/password/reset/{token}', [ResetPasswordController::class, 'showResetForm']);
 * Route::post('/password/reset', [ResetPasswordController::class, 'reset']);
 * 
 * Funcionalidades:
 * 1. Solicitar reset de senha (enviar email)
 * 2. Validar token de reset
 * 3. Redefinir senha com novo token
 */
@Controller
@RequestMapping("/auth")
public class PasswordResetController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private EmailService emailService;
    
    /**
     * 📧 Mostrar formulário de solicitação de reset
     * 
     * Equivale ao Laravel:
     * public function showLinkRequestForm() {
     *     return view('auth.passwords.email');
     * }
     */
    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-password";
    }
    
    /**
     * 📤 Enviar email de reset de senha
     * 
     * Equivale ao Laravel:
     * public function sendResetLinkEmail(Request $request) {
     *     $user = User::where('email', $request->email)->first();
     *     // Enviar email com token...
     * }
     */
    @PostMapping(value = "/forgot-password", produces = "application/json")
    @ResponseBody
    public Map<String, Object> sendResetLink(@RequestParam String email) {
        System.out.println("🔐 Solicitação de reset para email: " + email);
        System.out.println("📨 Content-Type será: application/json");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 🔍 Buscar usuário pelo email
            User user = userRepository.findByEmail(email.trim().toLowerCase()).orElse(null);
            
            if (user == null) {
                response.put("success", false);
                response.put("message", "Email não encontrado em nosso sistema");
                response.put("type", "error");
                return response;
            }
            
            // 🎯 Gerar token único de reset
            String resetToken = UUID.randomUUID().toString();
            LocalDateTime tokenExpiry = LocalDateTime.now().plusHours(1); // Expira em 1 hora
            
            // 💾 Salvar token no usuário (em produção, usar tabela separada)
            user.setResetToken(resetToken);
            user.setResetTokenExpiry(tokenExpiry);
            userRepository.save(user);
            
            // 📧 ENVIAR EMAIL REAL (equivalente ao Mail::send() do Laravel)
            try {
                emailService.sendResetPasswordEmail(user, resetToken);
                System.out.println("✅ Email de reset enviado com sucesso para: " + email);
            } catch (Exception emailError) {
                System.out.println("⚠️ Erro ao enviar email, mas token foi salvo: " + emailError.getMessage());
                // Continuamos mesmo se o email falhar (token ainda é válido)
            }
            
            String resetUrl = "http://localhost:8080/auth/reset-password?token=" + resetToken;
            
            response.put("success", true);
            response.put("message", "Link de reset enviado para seu email! Verifique sua caixa de entrada.");
            response.put("type", "success");
            response.put("resetUrl", resetUrl); // Para teste (remover em produção)
            
        } catch (Exception e) {
            System.out.println("❌ Erro ao enviar reset: " + e.getMessage());
            response.put("success", false);
            response.put("message", "Erro interno. Tente novamente mais tarde.");
            response.put("type", "error");
        }
        
        return response;
    }
    
    /**
     * 🔍 Mostrar formulário de nova senha
     * 
     * Equivale ao Laravel:
     * public function showResetForm($token) {
     *     return view('auth.passwords.reset', ['token' => $token]);
     * }
     */
    @GetMapping("/reset-password")
    public String showResetForm(@RequestParam String token, Model model, RedirectAttributes redirectAttributes) {
        System.out.println("🔍 Validando token de reset: " + token);
        
        // 🔍 Buscar usuário pelo token
        User user = userRepository.findByResetToken(token).orElse(null);
        
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "Token de reset inválido ou não encontrado");
            return "redirect:/auth/login";
        }
        
        // ⏰ Verificar se token expirou
        if (user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            redirectAttributes.addFlashAttribute("error", "Token de reset expirou. Solicite um novo link.");
            return "redirect:/auth/forgot-password";
        }
        
        model.addAttribute("token", token);
        model.addAttribute("email", user.getEmail());
        return "reset-password";
    }
    
    /**
     * 🔄 Redefinir senha com token
     * 
     * Equivale ao Laravel:
     * public function reset(Request $request) {
     *     $user = User::where('reset_token', $request->token)->first();
     *     $user->password = Hash::make($request->password);
     * }
     */
    @PostMapping("/password-reset-process")
    @ResponseBody
    public Map<String, Object> resetPassword(@RequestParam String token, 
                                           @RequestParam String password,
                                           @RequestParam String passwordConfirm) {
        System.out.println("🔄 Redefinindo senha com token: " + token);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 🔍 Buscar usuário pelo token
            User user = userRepository.findByResetToken(token).orElse(null);
            
            if (user == null) {
                response.put("success", false);
                response.put("message", "Token de reset inválido");
                response.put("type", "error");
                return response;
            }
            
            // ⏰ Verificar se token expirou
            if (user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
                response.put("success", false);
                response.put("message", "Token de reset expirou. Solicite um novo link.");
                response.put("type", "error");
                return response;
            }
            
            // ✅ Validar senhas
            if (password == null || password.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Nova senha é obrigatória");
                response.put("type", "error");
                return response;
            }
            
            if (password.length() < 6) {
                response.put("success", false);
                response.put("message", "Nova senha deve ter pelo menos 6 caracteres");
                response.put("type", "error");
                return response;
            }
            
            if (!password.equals(passwordConfirm)) {
                response.put("success", false);
                response.put("message", "Confirmação de senha não confere");
                response.put("type", "error");
                return response;
            }
            
            // 🔐 Criptografar e salvar nova senha
            System.out.println("=== 🔐 DEBUG RESET DE SENHA - INÍCIO ===");
            System.out.println("📧 Email do usuário: " + user.getEmail());
            System.out.println("🔓 Senha ANTIGA no banco: " + user.getPassword());
            System.out.println("🔑 Senha NOVA digitada (RAW): '" + password + "'");
            
            String encodedPassword = passwordEncoder.encode(password);
            System.out.println("🔐 Senha NOVA criptografada: " + encodedPassword);
            
            user.setPassword(encodedPassword);
            user.setResetToken(null); // Limpar token usado
            user.setResetTokenExpiry(null);
            
            // 💾 SALVAR NO BANCO
            User savedUser = userRepository.save(user);
            System.out.println("💾 USUÁRIO SALVO! Hash final no banco: " + savedUser.getPassword());
            
            // 🧪 TESTE IMEDIATO DE VERIFICAÇÃO
            System.out.println("=== 🧪 TESTE DE VERIFICAÇÃO IMEDIATA ===");
            boolean passwordMatches = passwordEncoder.matches(password, savedUser.getPassword());
            System.out.println("🔍 Teste passwordEncoder.matches('" + password + "', hash_banco): " + passwordMatches);
            
            // 🔍 BUSCAR USUÁRIO NOVAMENTE DO BANCO PARA CONFIRMAR
            User userFromDb = userRepository.findByEmail(user.getEmail()).orElse(null);
            if (userFromDb != null) {
                System.out.println("🗄️ Hash recuperado do banco: " + userFromDb.getPassword());
                boolean dbPasswordMatches = passwordEncoder.matches(password, userFromDb.getPassword());
                System.out.println("� Teste com usuário do banco: " + dbPasswordMatches);
            }
            System.out.println("=== 🔐 DEBUG RESET DE SENHA - FIM ===");
            
            response.put("success", true);
            response.put("message", "Senha redefinida com sucesso! Você pode fazer login com sua nova senha.");
            response.put("type", "success");
            response.put("redirectUrl", "/auth/login");
            
        } catch (Exception e) {
            System.out.println("❌ Erro ao redefinir senha: " + e.getMessage());
            response.put("success", false);
            response.put("message", "Erro interno. Tente novamente mais tarde.");
            response.put("type", "error");
        }
        
        return response;
    }
    
    /**
     * 🧪 ENDPOINT DE TESTE - Para debug manual
     * REMOVER EM PRODUÇÃO!
     */
    @GetMapping("/test-password")
    @ResponseBody  
    public Map<String, Object> testPassword(@RequestParam String email, 
                                           @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();
        
        System.out.println("=== 🧪 ENDPOINT DE TESTE MANUAL ===");
        System.out.println("📧 Email para teste: " + email);
        System.out.println("🔑 Senha para teste: '" + password + "'");
        
        try {
            // Buscar usuário
            User user = userRepository.findByEmail(email.toLowerCase()).orElse(null);
            if (user == null) {
                response.put("success", false);
                response.put("message", "Usuário não encontrado");
                return response;
            }
            
            // Teste de senha
            boolean matches = passwordEncoder.matches(password, user.getPassword());
            
            response.put("success", true);
            response.put("email", email);
            response.put("passwordMatches", matches);
            response.put("hashInDatabase", user.getPassword());
            response.put("rawPasswordTested", password);
            
            System.out.println("🔍 Resultado do teste: " + matches);
            
        } catch (Exception e) {
            response.put("success", false);  
            response.put("message", "Erro: " + e.getMessage());
        }
        
        return response;
    }
}