package com.portfolio.crud.controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.portfolio.crud.model.Product;
import com.portfolio.crud.service.FileUploadService;
import com.portfolio.crud.service.ProductService;

import jakarta.validation.Valid;

/**
 * 📦 ProductController - CRUD Completo de Produtos com Upload de Imagem
 * 
 * ═══════════════════════════════════════════════════════════════════
 * 🎓 COMPARAÇÃO LARAVEL VS SPRING BOOT - CRUD COM UPLOAD
 * ═══════════════════════════════════════════════════════════════════
 * 
 * LARAVEL (PHP) - ProductController:
 * -----------------------------------
 * 
 * 1. LISTAR (Index):
 *    public function index() {
 *        $products = Product::all();
 *        return view('products.index', compact('products'));
 *    }
 * 
 * 2. MOSTRAR (Show):
 *    public function show($id) {
 *        $product = Product::findOrFail($id);
 *        return view('products.show', compact('product'));
 *    }
 * 
 * 3. CRIAR (Create + Store):
 *    public function create() {
 *        return view('products.create');
 *    }
 *    
 *    public function store(Request $request) {
 *        $validated = $request->validate([...]);
 *        
 *        if ($request->hasFile('image')) {
 *            $path = $request->file('image')->store('products', 'public');
 *            $validated['image'] = $path;
 *        }
 *        
 *        Product::create($validated);
 *        return redirect()->route('products.index')->with('success', 'Criado!');
 *    }
 * 
 * 4. EDITAR (Edit + Update):
 *    public function edit($id) {
 *        $product = Product::findOrFail($id);
 *        return view('products.edit', compact('product'));
 *    }
 *    
 *    public function update(Request $request, $id) {
 *        $product = Product::findOrFail($id);
 *        $validated = $request->validate([...]);
 *        
 *        if ($request->hasFile('image')) {
 *            Storage::delete($product->image); // Deletar antiga
 *            $validated['image'] = $request->file('image')->store('products', 'public');
 *        }
 *        
 *        $product->update($validated);
 *        return redirect()->route('products.index')->with('success', 'Atualizado!');
 *    }
 * 
 * 5. DELETAR (Destroy):
 *    public function destroy($id) {
 *        $product = Product::findOrFail($id);
 *        
 *        if ($product->image) {
 *            Storage::delete($product->image); // Deletar imagem
 *        }
 *        
 *        $product->delete();
 *        return redirect()->route('products.index')->with('success', 'Deletado!');
 *    }
 * 
 * 
 * SPRING BOOT (JAVA) - ProductController:
 * ----------------------------------------
 * Tudo abaixo com anotações @GetMapping, @PostMapping, etc.
 * 
 * ═══════════════════════════════════════════════════════════════════
 * 
 * 💡 PRINCIPAIS DIFERENÇAS:
 * 
 * Laravel:
 * - Route::resource('products', ProductController::class) // Rotas automáticas
 * - $request->file('image')->store() // Upload simplificado
 * - Storage::delete() // Deletar arquivo
 * - return redirect()->route('products.index')
 * - return view('products.index', compact('products'))
 * 
 * Spring Boot:
 * - @GetMapping, @PostMapping manual para cada rota
 * - FileUploadService.saveFile() // Upload manual
 * - FileUploadService.deleteFile() // Deletar arquivo
 * - return "redirect:/products"
 * - return "products/index" + model.addAttribute("products", products)
 * 
 * ═══════════════════════════════════════════════════════════════════
 */
@Controller
@RequestMapping("/products")
public class ProductController {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private FileUploadService fileUploadService;
    
    /**
     * 📋 LISTAR todos os produtos
     * 
     * Laravel: Route::get('/products', [ProductController::class, 'index'])
     * Spring Boot: @GetMapping("")
     * 
     * URL: GET /products
     */
    @GetMapping("")
    public String index(Model model) {
        logger.info("📋 ProductController.index() - Listando todos os produtos");
        
        // Laravel: $products = Product::all();
        // Spring Boot: List<Product> products = productService.findAll();
        List<Product> products = productService.findAll();
        
        // Laravel: return view('products.index', compact('products'));
        // Spring Boot: model.addAttribute + return "products/index"
        model.addAttribute("products", products);
        
        return "products/index";
    }
    
    /**
     * 👁️ VISUALIZAR um produto específico
     * 
     * Laravel: Route::get('/products/{id}', [ProductController::class, 'show'])
     * Spring Boot: @GetMapping("/{id}")
     * 
     * URL: GET /products/1
     */
    @GetMapping("/{id}")
    public String show(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        logger.info("👁️ ProductController.show() - Visualizando produto ID: " + id);
        
        // Laravel: $product = Product::findOrFail($id);
        // Spring Boot: Optional<Product> productOpt = productService.findById(id);
        Optional<Product> productOpt = productService.findById(id);
        
        if (productOpt.isEmpty()) {
            // Laravel: abort(404, 'Produto não encontrado');
            redirectAttributes.addFlashAttribute("error", "❌ Produto não encontrado!");
            return "redirect:/products";
        }
        
        Product product = productOpt.get();
        model.addAttribute("product", product);
        
        return "products/show";
    }
    
    /**
     * ➕ FORMULÁRIO para criar novo produto
     * 
     * Laravel: Route::get('/products/create', [ProductController::class, 'create'])
     * Spring Boot: @GetMapping("/new")
     * 
     * URL: GET /products/new
     */
    @GetMapping("/new")
    public String create(Model model) {
        logger.info("➕ ProductController.create() - Exibindo formulário de criação");
        
        // Laravel: return view('products.create');
        // Spring Boot: model.addAttribute(new Product()) para binding
        model.addAttribute("product", new Product());
        
        return "products/form";
    }
    
    /**
     * 💾 SALVAR novo produto (com upload de imagem)
     * 
     * Laravel: Route::post('/products', [ProductController::class, 'store'])
     * Spring Boot: @PostMapping("")
     * 
     * URL: POST /products
     */
    // Constante para substituir número mágico (Clean Code)
    private static final int MAX_IMAGE_SIZE_MB = 5;

    @PostMapping("")
    public String store(
            @Valid @ModelAttribute("product") Product product,
            BindingResult result,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        logger.info("💾 ProductController.store() - Criando novo produto: " + product.getName());
        
        // 1️⃣ Validar erros de formulário
        // Laravel: $request->validate([...]) lança exceção automaticamente
        // Spring Boot: if (result.hasErrors()) return "products/form"
        if (result.hasErrors()) {
            logger.warn("⚠️ Erros de validação: " + result.getAllErrors());
            model.addAttribute("product", product);
            return "products/form";
        }
        
        // 2️⃣ Upload de imagem (se enviada)
        // Laravel: if ($request->hasFile('image')) { $path = $request->file('image')->store('products', 'public'); }
        // Spring Boot: if (imageFile != null && !imageFile.isEmpty()) { String path = fileUploadService.saveFile(...); }
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                logger.info("📸 Upload de imagem: " + imageFile.getOriginalFilename());
                
                // Clean Code: Uso de constante em vez de "5" (número mágico)
                if (!fileUploadService.isFileSizeValid(imageFile, MAX_IMAGE_SIZE_MB)) {
                    model.addAttribute("error", "❌ Imagem muito grande! Máximo: " + MAX_IMAGE_SIZE_MB + "MB");
                    model.addAttribute("product", product);
                    return "products/form";
                }
                
                // Salvar arquivo
                String imagePath = fileUploadService.saveFile(imageFile, "products");
                product.setImagePath(imagePath);
                
                logger.info("✅ Imagem salva: " + imagePath);
                
            } catch (IOException e) {
                logger.error("❌ Erro ao fazer upload: " + e.getMessage());
                model.addAttribute("error", "❌ Erro ao fazer upload da imagem: " + e.getMessage());
                model.addAttribute("product", product);
                return "products/form";
            }
        }
        
        // 3️⃣ Salvar no banco (Agora inclui validações SOLID injetadas no service)
        // Laravel: Product::create($validated);
        // Spring Boot: productService.save(product);
        try {
            productService.save(product);
        } catch (IllegalArgumentException e) {
            // Captura erros das validações SOLID customizadas
            model.addAttribute("error", "❌ Erro de validação: " + e.getMessage());
            model.addAttribute("product", product);
            return "products/form";
        }
        
        logger.info("✅ Produto criado com sucesso! ID: " + product.getId());
        
        // Laravel: return redirect()->route('products.index')->with('success', 'Produto criado!');
        // Spring Boot: redirectAttributes.addFlashAttribute + return "redirect:/products"
        redirectAttributes.addFlashAttribute("success", "✅ Produto criado com sucesso!");
        
        return "redirect:/products";
    }
    
    /**
     * ✏️ FORMULÁRIO para editar produto
     * 
     * Laravel: Route::get('/products/{id}/edit', [ProductController::class, 'edit'])
     * Spring Boot: @GetMapping("/{id}/edit")
     * 
     * URL: GET /products/1/edit
     */
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        logger.info("✏️ ProductController.edit() - Editando produto ID: " + id);
        
        // Laravel: $product = Product::findOrFail($id);
        Optional<Product> productOpt = productService.findById(id);
        
        if (productOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "❌ Produto não encontrado!");
            return "redirect:/products";
        }
        
        Product product = productOpt.get();
        model.addAttribute("product", product);
        model.addAttribute("isEdit", true); // Flag para o formulário saber que é edição
        
        return "products/form";
    }
    
    /**
     * 🔄 ATUALIZAR produto existente (com upload de imagem)
     * 
     * Laravel: Route::put('/products/{id}', [ProductController::class, 'update'])
     * Spring Boot: @PostMapping("/{id}") (HTML não suporta PUT, usamos POST)
     * 
     * URL: POST /products/1
     */
    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("product") Product product,
            BindingResult result,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        logger.info("🔄 ProductController.update() - Atualizando produto ID: " + id);
        
        // 1️⃣ Validar erros
        if (result.hasErrors()) {
            logger.warn("⚠️ Erros de validação: " + result.getAllErrors());
            model.addAttribute("product", product);
            model.addAttribute("isEdit", true);
            return "products/form";
        }
        
        // 2️⃣ Buscar produto existente
        // Laravel: $product = Product::findOrFail($id);
        Optional<Product> existingProductOpt = productService.findById(id);
        
        if (existingProductOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "❌ Produto não encontrado!");
            return "redirect:/products";
        }
        
        Product existingProduct = existingProductOpt.get();
        String oldImagePath = existingProduct.getImagePath(); // Guardar path antigo
        
        // 3️⃣ Upload de nova imagem (opcional)
        // Laravel: if ($request->hasFile('image')) { Storage::delete($old); $new = $request->file('image')->store(...); }
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                logger.info("📸 Upload de nova imagem: " + imageFile.getOriginalFilename());
                
                // Clean Code: Uso de constante
                if (!fileUploadService.isFileSizeValid(imageFile, MAX_IMAGE_SIZE_MB)) {
                    model.addAttribute("error", "❌ Imagem muito grande! Máximo: " + MAX_IMAGE_SIZE_MB + "MB");
                    model.addAttribute("product", product);
                    model.addAttribute("isEdit", true);
                    return "products/form";
                }
                
                // Salvar nova imagem
                String newImagePath = fileUploadService.saveFile(imageFile, "products");
                product.setImagePath(newImagePath);
                
                // Deletar imagem antiga (se existir)
                if (oldImagePath != null && !oldImagePath.isEmpty()) {
                    fileUploadService.deleteFile(oldImagePath);
                    logger.info("🗑️ Imagem antiga deletada: " + oldImagePath);
                }
                
                logger.info("✅ Nova imagem salva: " + newImagePath);
                
            } catch (IOException e) {
                logger.error("❌ Erro ao fazer upload: " + e.getMessage());
                model.addAttribute("error", "❌ Erro ao fazer upload da imagem: " + e.getMessage());
                model.addAttribute("product", product);
                model.addAttribute("isEdit", true);
                return "products/form";
            }
        } else {
            // Se não enviou nova imagem, manter a antiga
            product.setImagePath(oldImagePath);
        }
        
        // 4️⃣ Atualizar dados
        product.setId(id); // Garantir que o ID está correto
        
        // Laravel: $product->update($validated);
        // Spring Boot: productService.save(product);
        try {
            productService.save(product);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", "❌ Erro de validação: " + e.getMessage());
            model.addAttribute("product", product);
            model.addAttribute("isEdit", true);
            return "products/form";
        }
        
        logger.info("✅ Produto atualizado com sucesso! ID: " + id);
        
        redirectAttributes.addFlashAttribute("success", "✅ Produto atualizado com sucesso!");
        
        return "redirect:/products";
    }
    
    /**
     * 🗑️ DELETAR produto (e sua imagem) - APENAS ADMIN E GESTOR
     * 
     * Laravel: Route::delete('/products/{id}', [ProductController::class, 'destroy'])
     *          ->middleware('role:admin|gestor');
     * 
     * Spring Boot: @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')")
     * 
     * URL: POST /products/1/delete
     */
    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'GESTOR')") // Laravel: Gate::allows('delete-product')
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        logger.info("🗑️ ProductController.delete() - Deletando produto ID: " + id);
        
        // 1️⃣ Buscar produto
        // Laravel: $product = Product::findOrFail($id);
        Optional<Product> productOpt = productService.findById(id);
        
        if (productOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "❌ Produto não encontrado!");
            return "redirect:/products";
        }
        
        Product product = productOpt.get();
        
        // 2️⃣ Deletar imagem (se existir)
        // Laravel: if ($product->image) { Storage::delete($product->image); }
        if (product.getImagePath() != null && !product.getImagePath().isEmpty()) {
            boolean deleted = fileUploadService.deleteFile(product.getImagePath());
            if (deleted) {
                logger.info("🗑️ Imagem deletada: " + product.getImagePath());
            }
        }
        
        // 3️⃣ Deletar produto do banco
        // Laravel: $product->delete();
        // Spring Boot: productService.deleteById(id);
        productService.deleteById(id);
        
        logger.info("✅ Produto deletado com sucesso! ID: " + id);
        
        // Laravel: return redirect()->route('products.index')->with('success', 'Produto deletado!');
        redirectAttributes.addFlashAttribute("success", "✅ Produto deletado com sucesso!");
        
        return "redirect:/products";
    }
}
