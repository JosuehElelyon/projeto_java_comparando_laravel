package com.portfolio.crud.controller;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.portfolio.crud.enums.Role;
import com.portfolio.crud.model.User;
import com.portfolio.crud.service.UserService;

import jakarta.validation.Valid;

/**
 * 👥 UserController - Gerenciamento de Usuários (APENAS ADMIN)
 * 
 * Laravel equivalente:
 * Route::middleware(['auth', 'role:admin'])->group(function() {
 *     Route::resource('users', UserController::class);
 * });
 * 
 * Spring Boot:
 * @PreAuthorize("hasRole('ADMIN')") em TODA a classe
 * 
 * Funcionalidades:
 * - Listar todos os usuários
 * - Criar novo usuário
 * - Editar usuário existente
 * - Deletar usuário
 * - Atribuir roles (ADMIN, GESTOR, FUNCIONARIO)
 */
@Controller
@RequestMapping("/users")
@PreAuthorize("hasRole('ADMIN')") // 🔐 TODA a classe só ADMIN acessa
public class UserController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * 📋 LISTAR todos os usuários
     * 
     * Laravel: Route::get('/users', [UserController::class, 'index'])
     * Spring Boot: @GetMapping("")
     * 
     * URL: GET /users
     */
    @GetMapping("")
    public String index(Model model) {
        logger.info("👥 UserController.index() - Listando todos os usuários");
        
        List<User> users = userService.findAll();
        model.addAttribute("users", users);
        
        return "users/index";
    }
    
    /**
     * 📝 FORMULÁRIO para criar novo usuário
     * 
     * Laravel: Route::get('/users/create', [UserController::class, 'create'])
     * Spring Boot: @GetMapping("/create")
     * 
     * URL: GET /users/create
     */
    @GetMapping("/create")
    public String create(Model model) {
        logger.info("📝 UserController.create() - Exibindo formulário de criação");
        
        User user = new User();
        user.setRole(Role.FUNCIONARIO); // Role padrão
        
        model.addAttribute("user", user);
        model.addAttribute("roles", Role.values()); // Todos os roles disponíveis
        model.addAttribute("isEdit", false);
        
        return "users/form";
    }
    
    /**
     * 💾 SALVAR novo usuário
     * 
     * Laravel: Route::post('/users', [UserController::class, 'store'])
     * Spring Boot: @PostMapping("")
     * 
     * URL: POST /users
     */
    @PostMapping("")
    public String store(
            @Valid @ModelAttribute("user") User user,
            BindingResult result,
            @RequestParam("password") String password,
            @RequestParam("passwordConfirm") String passwordConfirm,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        logger.info("💾 UserController.store() - Criando novo usuário: " + user.getEmail());
        
        // 1️⃣ Validar erros de formulário
        if (result.hasErrors()) {
            logger.warn("⚠️ Erros de validação: " + result.getAllErrors());
            model.addAttribute("roles", Role.values());
            model.addAttribute("isEdit", false);
            return "users/form";
        }
        
        // 2️⃣ Verificar se email já existe
        if (userService.existsByEmail(user.getEmail())) {
            model.addAttribute("error", "❌ Este email já está cadastrado!");
            model.addAttribute("roles", Role.values());
            model.addAttribute("isEdit", false);
            return "users/form";
        }
        
        // 3️⃣ Validar senhas
        if (password == null || password.isEmpty()) {
            model.addAttribute("error", "❌ Senha é obrigatória!");
            model.addAttribute("roles", Role.values());
            model.addAttribute("isEdit", false);
            return "users/form";
        }
        
        if (!password.equals(passwordConfirm)) {
            model.addAttribute("error", "❌ As senhas não coincidem!");
            model.addAttribute("roles", Role.values());
            model.addAttribute("isEdit", false);
            return "users/form";
        }
        
        // 4️⃣ Criptografar senha
        user.setPassword(passwordEncoder.encode(password));
        
        // 5️⃣ Salvar no banco
        userService.save(user);
        
        logger.info("✅ Usuário criado com sucesso! ID: " + user.getId());
        
        redirectAttributes.addFlashAttribute("success", "✅ Usuário criado com sucesso!");
        return "redirect:/users";
    }
    
    /**
     * 👁️ VER detalhes de um usuário
     * 
     * Laravel: Route::get('/users/{id}', [UserController::class, 'show'])
     * Spring Boot: @GetMapping("/{id}")
     * 
     * URL: GET /users/1
     */
    @GetMapping("/{id}")
    public String show(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        logger.info("👁️ UserController.show() - Exibindo usuário ID: " + id);
        
        Optional<User> userOpt = userService.findById(id);
        
        if (userOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "❌ Usuário não encontrado!");
            return "redirect:/users";
        }
        
        model.addAttribute("user", userOpt.get());
        return "users/show";
    }
    
    /**
     * ✏️ FORMULÁRIO para editar usuário
     * 
     * Laravel: Route::get('/users/{id}/edit', [UserController::class, 'edit'])
     * Spring Boot: @GetMapping("/{id}/edit")
     * 
     * URL: GET /users/1/edit
     */
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        logger.info("✏️ UserController.edit() - Editando usuário ID: " + id);
        
        Optional<User> userOpt = userService.findById(id);
        
        if (userOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "❌ Usuário não encontrado!");
            return "redirect:/users";
        }
        
        model.addAttribute("user", userOpt.get());
        model.addAttribute("roles", Role.values());
        model.addAttribute("isEdit", true);
        
        return "users/form";
    }
    
    /**
     * 🔄 ATUALIZAR usuário existente
     * 
     * Laravel: Route::put('/users/{id}', [UserController::class, 'update'])
     * Spring Boot: @PostMapping("/{id}") (HTML não suporta PUT)
     * 
     * URL: POST /users/1
     */
    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("user") User user,
            BindingResult result,
            @RequestParam(value = "password", required = false) String password,
            @RequestParam(value = "passwordConfirm", required = false) String passwordConfirm,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        logger.info("🔄 UserController.update() - Atualizando usuário ID: " + id);
        
        // 1️⃣ Validar erros
        if (result.hasErrors()) {
            logger.warn("⚠️ Erros de validação: " + result.getAllErrors());
            model.addAttribute("roles", Role.values());
            model.addAttribute("isEdit", true);
            return "users/form";
        }
        
        // 2️⃣ Buscar usuário existente
        Optional<User> existingUserOpt = userService.findById(id);
        
        if (existingUserOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "❌ Usuário não encontrado!");
            return "redirect:/users";
        }
        
        User existingUser = existingUserOpt.get();
        
        // 3️⃣ Atualizar dados
        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        existingUser.setRole(user.getRole());
        
        // 4️⃣ Atualizar senha (se fornecida)
        if (password != null && !password.isEmpty()) {
            if (!password.equals(passwordConfirm)) {
                model.addAttribute("error", "❌ As senhas não coincidem!");
                model.addAttribute("roles", Role.values());
                model.addAttribute("isEdit", true);
                model.addAttribute("user", existingUser);
                return "users/form";
            }
            existingUser.setPassword(passwordEncoder.encode(password));
        }
        
        // 5️⃣ Salvar
        userService.save(existingUser);
        
        logger.info("✅ Usuário atualizado com sucesso! ID: " + id);
        
        redirectAttributes.addFlashAttribute("success", "✅ Usuário atualizado com sucesso!");
        return "redirect:/users";
    }
    
    /**
     * 🗑️ DELETAR usuário - APENAS ADMIN
     * 
     * Laravel: Route::delete('/users/{id}', [UserController::class, 'destroy'])
     * Spring Boot: @PostMapping("/{id}/delete")
     * 
     * URL: POST /users/1/delete
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        logger.info("🗑️ UserController.delete() - Deletando usuário ID: " + id);
        
        Optional<User> userOpt = userService.findById(id);
        
        if (userOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "❌ Usuário não encontrado!");
            return "redirect:/users";
        }
        
        // Deletar
        userService.delete(id);
        
        logger.info("✅ Usuário deletado com sucesso! ID: " + id);
        
        redirectAttributes.addFlashAttribute("success", "✅ Usuário deletado com sucesso!");
        return "redirect:/users";
    }
}
