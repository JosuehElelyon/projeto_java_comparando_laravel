package com.portfolio.crud.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.portfolio.crud.repository.UserRepository;

/**
 * 🌐 API Controller para Validações em Tempo Real
 * 
 * Equivalente às validações AJAX do Laravel:
 * Route::post('/api/validate-email', [UserController::class, 'validateEmail']);
 * 
 * Este controller fornece endpoints REST para validações em tempo real
 * dos campos do formulário, similar ao que fazemos no Laravel com AJAX.
 */
@RestController
@RequestMapping("/api/users")
public class UserValidationController {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * 📧 Verificar se email existe no banco de dados
     * 
     * Equivale ao Laravel:
     * public function checkEmail(Request $request) {
     *     $exists = User::where('email', $request->email)->exists();
     *     return response()->json(['exists' => $exists]);
     * }
     * 
     * @param email Email a ser verificado
     * @return JSON com status de existência
     */
    @GetMapping("/check-email")
    public Map<String, Object> checkEmailExists(@RequestParam String email) {
        System.out.println("🔍 API: Verificando email: " + email);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 🗄️ Busca no banco - equivale ao User::where('email')->exists()
            boolean exists = userRepository.existsByEmail(email.trim().toLowerCase());
            
            response.put("exists", exists);
            response.put("email", email);
            response.put("message", exists ? "Email encontrado no sistema" : "Email não cadastrado");
            response.put("status", "success");
            
            System.out.println("✅ Email " + email + " existe: " + exists);
            
        } catch (Exception e) {
            System.out.println("❌ Erro ao verificar email: " + e.getMessage());
            response.put("exists", false);
            response.put("email", email);
            response.put("message", "Erro interno ao verificar email");
            response.put("status", "error");
        }
        
        return response;
    }
    
    /**
     * 🔐 Verificar força da senha
     * 
     * Equivale ao Laravel:
     * public function validatePassword(Request $request) {
     *     $strength = $this->calculatePasswordStrength($request->password);
     *     return response()->json($strength);
     * }
     * 
     * @param password Senha a ser validada
     * @return JSON com análise da senha
     */
    @PostMapping("/validate-password")
    public Map<String, Object> validatePassword(@RequestParam String password) {
        System.out.println("🔐 API: Validando força da senha");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 💪 Calcular força da senha
            int score = 0;
            StringBuilder suggestions = new StringBuilder();
            
            // Comprimento
            if (password.length() >= 8) score += 25;
            else suggestions.append("pelo menos 8 caracteres, ");
            
            // Letras minúsculas
            if (password.matches(".*[a-z].*")) score += 15;
            else suggestions.append("letras minúsculas, ");
            
            // Letras maiúsculas  
            if (password.matches(".*[A-Z].*")) score += 15;
            else suggestions.append("letras maiúsculas, ");
            
            // Números
            if (password.matches(".*\\d.*")) score += 15;
            else suggestions.append("números, ");
            
            // Símbolos
            if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) score += 15;
            else suggestions.append("símbolos (!@#$...), ");
            
            // Bônus por comprimento
            if (password.length() >= 12) score += 15;
            
            String level;
            String color;
            if (score >= 80) {
                level = "forte";
                color = "success";
            } else if (score >= 50) {
                level = "média";
                color = "warning";
            } else {
                level = "fraca";
                color = "danger";
            }
            
            response.put("score", Math.min(score, 100));
            response.put("level", level);
            response.put("color", color);
            response.put("valid", score >= 50);
            response.put("suggestions", suggestions.toString().replaceAll(", $", ""));
            response.put("status", "success");
            
            System.out.println("✅ Força da senha calculada: " + level + " (" + score + "%)");
            
        } catch (Exception e) {
            System.out.println("❌ Erro ao validar senha: " + e.getMessage());
            response.put("valid", false);
            response.put("message", "Erro ao validar senha");
            response.put("status", "error");
        }
        
        return response;
    }
    
    /**
     * � Validar email para reset de senha
     * 
     * Endpoint específico para o fluxo de reset de senha que retorna
     * informações mais detalhadas sobre o usuário encontrado.
     * 
     * Equivale ao Laravel:
     * public function validateEmailForReset(Request $request) {
     *     $user = User::where('email', $request->email)->first();
     *     return response()->json([
     *         'exists' => !!$user,
     *         'canReset' => !!$user && $user->email_verified_at
     *     ]);
     * }
     * 
     * @param email Email para validação de reset
     * @return JSON com informações para reset
     */
    @GetMapping("/validate-reset-email")
    public Map<String, Object> validateEmailForReset(@RequestParam String email) {
        System.out.println("🔐 API: Validando email para reset: " + email);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean exists = userRepository.existsByEmail(email.trim().toLowerCase());
            
            response.put("exists", exists);
            response.put("email", email);
            response.put("canReset", exists); // Para futuras implementações (email verificado, etc)
            
            if (exists) {
                response.put("message", "Email encontrado. Você pode solicitar o reset de senha.");
                response.put("type", "success");
            } else {
                response.put("message", "Este email não está cadastrado no sistema.");
                response.put("type", "error");
            }
            
            response.put("status", "success");
            
            System.out.println("✅ Validação reset - Email " + email + " existe: " + exists);
            
        } catch (Exception e) {
            System.out.println("❌ Erro na validação de reset: " + e.getMessage());
            response.put("exists", false);
            response.put("canReset", false);
            response.put("message", "Erro interno ao validar email");
            response.put("type", "error");
            response.put("status", "error");
        }
        
        return response;
    }

    /**
     * �📊 Obter estatísticas do sistema (futuro)
     * Para implementações futuras de dashboards
     */
    @GetMapping("/stats")
    public Map<String, Object> getSystemStats() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            long totalUsers = userRepository.count();
            
            response.put("totalUsers", totalUsers);
            response.put("status", "success");
            
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erro ao obter estatísticas");
        }
        
        return response;
    }
}