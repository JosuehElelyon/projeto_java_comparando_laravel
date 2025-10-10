package com.portfolio.crud.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.portfolio.crud.model.User;
import com.portfolio.crud.service.UserService;

/**
 * 👤 ProfileController - Perfil do Usuário Logado
 * 
 * Laravel equivalente:
 * Route::middleware('auth')->group(function() {
 *     Route::get('/profile', [ProfileController::class, 'show']);
 *     Route::put('/profile', [ProfileController::class, 'update']);
 * });
 * 
 * Funcionalidades:
 * - Ver próprio perfil e role
 * - Editar próprio nome e email
 * - Trocar própria senha
 * - NÃO pode mudar próprio role
 */
@Controller
@RequestMapping("/profile")
public class ProfileController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * Ver próprio perfil
     * Laravel: Route::get('/profile', [ProfileController::class, 'show'])
     */
    @GetMapping("")
    public String show(Authentication authentication, Model model) {
        String email = authentication.getName();
        User user = userService.findByEmail(email);
        
        model.addAttribute("user", user);
        return "profile/show";
    }
    
    /**
     * Atualizar próprio perfil
     * Laravel: Route::put('/profile', [ProfileController::class, 'update'])
     */
    @PostMapping("")
    public String update(
            Authentication authentication,
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam(value = "currentPassword", required = false) String currentPassword,
            @RequestParam(value = "newPassword", required = false) String newPassword,
            @RequestParam(value = "newPasswordConfirm", required = false) String newPasswordConfirm,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        String currentEmail = authentication.getName();
        User user = userService.findByEmail(currentEmail);
        
        // Atualizar nome e email
        user.setName(name);
        user.setEmail(email);
        
        // Se quiser trocar senha
        if (newPassword != null && !newPassword.isEmpty()) {
            // Verificar senha atual
            if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPassword())) {
                redirectAttributes.addFlashAttribute("error", "❌ Current password is incorrect!");
                return "redirect:/profile";
            }
            
            // Verificar confirmação
            if (!newPassword.equals(newPasswordConfirm)) {
                redirectAttributes.addFlashAttribute("error", "❌ New passwords do not match!");
                return "redirect:/profile";
            }
            
            user.setPassword(passwordEncoder.encode(newPassword));
        }
        
        userService.save(user);
        
        redirectAttributes.addFlashAttribute("success", "✅ Profile updated successfully!");
        return "redirect:/profile";
    }
}
