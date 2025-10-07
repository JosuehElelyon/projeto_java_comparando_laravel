package com.portfolio.crud.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.portfolio.crud.model.User;
import com.portfolio.crud.service.ProductService;

/**
 * Controller para a página inicial
 * Similar ao controller de home do Laravel
 */
@Controller
public class HomeController {
    
    @Autowired
    private ProductService productService;
    
    /**
     * Página inicial
     * Equivale ao método index() de um HomeController do Laravel
     */
    @GetMapping("/")
    public String index(Model model) {
        // Obter usuário logado - Similar ao Auth::user() do Laravel
        User currentUser = AuthController.getCurrentUser();
        
        // Estatísticas para dashboard
        long totalProducts = productService.findAll().size();
        long inStockProducts = productService.findInStock().size();
        var categories = productService.getUniqueCategories();
        
        // Adicionar dados ao modelo
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("inStockProducts", inStockProducts);
        model.addAttribute("totalCategories", categories.size());
        model.addAttribute("categories", categories);
        
        return "home/index";
    }
    
    /**
     * Rota alternativa /home
     * Ambas "/" e "/home" redirecionam para a mesma página
     */
    @GetMapping("/home")
    public String home(Model model) {
        return index(model);
    }
}