package com.erp.erpbase.product;

import com.erp.erpbase.category.CategoryService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService service;
    private final CategoryService categoryService;

    public ProductController(ProductService service, CategoryService categoryService) {
        this.service = service;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listProducts(Model model) {
        model.addAttribute("activePage", "products");
        model.addAttribute("products", service.getAllProducts());
        return "products/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        prepareForm(model, new Product());
        return "products/form";
    }

    @PostMapping("/save")
    public String saveProduct(@Valid @ModelAttribute("product") Product product,
                              @RequestParam(required = false) Long categoryId,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareForm(model, product);
            return "products/form";
        }

        if (categoryId != null) {
            product.setCategory(categoryService.getById(categoryId));
        } else {
            product.setCategory(null);
        }

        boolean isNew = product.getId() == null;
        service.save(product);

        redirectAttributes.addFlashAttribute("successMessage",
                isNew ? "Product created successfully." : "Product updated successfully.");
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String editProduct(@PathVariable Long id, Model model) {
        prepareForm(model, service.getById(id));
        return "products/form";
    }

    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Product deactivated successfully.");
        return "redirect:/products";
    }

    private void prepareForm(Model model, Product product) {
        model.addAttribute("activePage", "products");
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.findAll());
    }
}
