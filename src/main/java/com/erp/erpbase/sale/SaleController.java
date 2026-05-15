package com.erp.erpbase.sale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/sales")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("activePage", "sales");
        model.addAttribute("sales", saleService.findRecent());
        return "sales/list";
    }

    @GetMapping("/{id}/receipt")
    public String receipt(@PathVariable Long id, Model model) {
        model.addAttribute("activePage", "sales");
        model.addAttribute("sale", saleService.getById(id));
        return "sales/receipt";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        saleService.cancelSale(id);
        redirectAttributes.addFlashAttribute("successMessage", "Sale cancelled and stock restored.");
        return "redirect:/sales";
    }
}
