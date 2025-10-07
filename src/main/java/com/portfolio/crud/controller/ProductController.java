package com.portfolio.crud.controller;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.portfolio.crud.model.Product;
import com.portfolio.crud.service.ProductService;

import jakarta.validation.Valid;

/**
 * Controller para Product - Similar aos Controllers do Laravel
 * 
 * Comparação Laravel vs Spring Boot:
 * 
 * Laravel: Route::get('/products', [ProductController::class, 'index'])
 * Spring Boot: @GetMapping("/products")
 * 
 * Laravel: return view('products.index', compact('products'))
 * Spring Boot: return "products/index" + model.addAttribute("products", products)
 * 
 * Laravel: return redirect()->route('products.index')->with('success', 'Produto criado!')
 * Spring Boot: return "redirect:/products" + redirectAttributes.addFlashAttribute("success", "Produto criado!")
 */
@Controller
@RequestMapping("/products")
public class ProductController {
    
    // Logger para DEBUG - Similar ao Log::info() do Laravel
    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);
    
    // Injeção de dependência - similar ao Laravel Service Container
    @Autowired
    private ProductService productService;
    
    /**
     * Listar todos os produtos com busca opcional
     * Equivale ao método index() do Laravel
     * 
     * Laravel: public function index(Request $request)
     * Spring Boot: @GetMapping public String index(...)
     */
    @GetMapping
    public String index(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            Model model) {
        
        // DEBUG - Similar ao dd() do Laravel ou Log::info()
        logger.info("🔍 DEBUG: Acessando listagem de produtos");
        logger.debug("📊 DEBUG: Parâmetros - search: {}, category: {}", search, category);
        
        List<Product> products;
        
        // Lógica de busca similar ao Laravel
        if (search != null && !search.trim().isEmpty()) {
            products = productService.search(search);
            model.addAttribute("search", search);
            logger.info("🔎 DEBUG: Busca realizada - {} produtos encontrados", products.size());
        } else if (category != null && !category.trim().isEmpty()) {
            products = productService.findByCategory(category);
            model.addAttribute("category", category);
            logger.info("📂 DEBUG: Filtro por categoria '{}' - {} produtos", category, products.size());
        } else {
            products = productService.findAll();
            logger.info("📋 DEBUG: Listagem completa - {} produtos", products.size());
        }
        
        // DEBUG - Mostrar produtos (similar ao dd() mas não para a execução)
        logger.debug("🔍 DEBUG: Lista de produtos: {}", products);
        
        // Adicionar dados à view - equivale ao compact() do Laravel
        model.addAttribute("products", products);
        model.addAttribute("categories", productService.getUniqueCategories());
        
        // Retornar view - equivale ao return view('products.index')
        return "products/index";
    }
    
    /**
     * Mostrar formulário de criação
     * Equivale ao método create() do Laravel
     */
    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("product", new Product());
        return "products/create";
    }
    
    /**
     * Salvar novo produto
     * Equivale ao método store() do Laravel
     * 
     * Laravel: public function store(Request $request)
     * Spring Boot: @PostMapping public String store(@Valid Product product, ...)
     */
    @PostMapping
    public String store(
            @Valid @ModelAttribute Product product,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        // Validação - similar ao Laravel Request Validation
        if (bindingResult.hasErrors()) {
            return "products/create";
        }
        
        // Verificar duplicidade
        if (productService.existsByName(product.getName())) {
            bindingResult.rejectValue("name", "duplicate", "Já existe um produto com este nome");
            return "products/create";
        }
        
        try {
            productService.save(product);
            // Flash message - equivale ao ->with('success', ...) do Laravel
            redirectAttributes.addFlashAttribute("success", "Produto criado com sucesso!");
            return "redirect:/products";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao criar produto: " + e.getMessage());
            return "redirect:/products/create";
        }
    }
    
    /**
     * Mostrar detalhes do produto
     * Equivale ao método show() do Laravel
     */
    @GetMapping("/{id}")
    public String show(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Product> product = productService.findById(id);
        
        if (product.isPresent()) {
            model.addAttribute("product", product.get());
            return "products/show";
        } else {
            redirectAttributes.addFlashAttribute("error", "Produto não encontrado");
            return "redirect:/products";
        }
    }
    
    /**
     * Mostrar formulário de edição
     * Equivale ao método edit() do Laravel
     */
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Product> product = productService.findById(id);
        
        if (product.isPresent()) {
            model.addAttribute("product", product.get());
            return "products/edit";
        } else {
            redirectAttributes.addFlashAttribute("error", "Produto não encontrado");
            return "redirect:/products";
        }
    }
    
    /**
     * Atualizar produto
     * Equivale ao método update() do Laravel
     */
    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute Product product,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            return "products/edit";
        }
        
        Optional<Product> existingProduct = productService.findById(id);
        if (!existingProduct.isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Produto não encontrado");
            return "redirect:/products";
        }
        
        try {
            product.setId(id);
            product.setCreatedAt(existingProduct.get().getCreatedAt());
            productService.save(product);
            redirectAttributes.addFlashAttribute("success", "Produto atualizado com sucesso!");
            
            // 🔍 VÁRIAS FORMAS DE VISUALIZAR O OBJETO COMPLETO:
            
            // 1️⃣ Forma simples - toString() automático do objeto
            logger.info("✏️ DEBUG: Produto atualizado: {}", product);
            
            // 2️⃣ Forma detalhada - mostrando cada campo
            logger.info("📋 DEBUG: Produto ID {} atualizado - Nome: '{}', Preço: R$ {}, Quantidade: {}, Categoria: '{}'", 
                    product.getId(), product.getName(), product.getPrice(), product.getQuantity(), product.getCategory());
            
            // 3️⃣ Forma comparativa - antes vs depois (opcional)
            logger.debug("🔄 DEBUG: ANTES: {} | DEPOIS: {}", existingProduct.get(), product);
            
            return "redirect:/products";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao atualizar produto: " + e.getMessage());
            return "redirect:/products/" + id + "/edit";
        }
    }
    
    /**
     * Deletar produto
     * Equivale ao método destroy() do Laravel
     */
    @PostMapping("/{id}/delete")
    public String destroy(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            if (productService.deleteById(id)) {
                redirectAttributes.addFlashAttribute("success", "Produto deletado com sucesso!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Produto não encontrado");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao deletar produto: " + e.getMessage());
        }
        
        return "redirect:/products";
    }
    
    /**
     * API REST - Listar produtos em JSON
     * Similar aos API Resources do Laravel
     */
    @GetMapping("/api")
    @ResponseBody
    public List<Product> apiIndex(@RequestParam(required = false) String search) {
        if (search != null && !search.trim().isEmpty()) {
            return productService.search(search);
        }
        return productService.findAll();
    }
    
    /**
     * API REST - Buscar produto específico em JSON
     */
    @GetMapping("/api/{id}")
    @ResponseBody
    public Product apiShow(@PathVariable Long id) {
        return productService.findById(id).orElse(null);
    }
}