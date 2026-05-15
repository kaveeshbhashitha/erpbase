package com.erp.erpbase.pos;

import com.erp.erpbase.customer.CustomerService;
import com.erp.erpbase.product.ProductService;
import com.erp.erpbase.sale.PaymentMethod;
import com.erp.erpbase.sale.Sale;
import com.erp.erpbase.sale.SaleService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pos")
public class PosController {

    private final ProductService productService;
    private final CustomerService customerService;
    private final PosCartService posCartService;
    private final SaleService saleService;

    public PosController(ProductService productService,
                         CustomerService customerService,
                         PosCartService posCartService,
                         SaleService saleService) {
        this.productService = productService;
        this.customerService = customerService;
        this.posCartService = posCartService;
        this.saleService = saleService;
    }

    @GetMapping
    public String pos(@RequestParam(required = false) String q, Model model, HttpSession session) {
        model.addAttribute("activePage", "pos");
        model.addAttribute("products", productService.searchForPos(q));
        model.addAttribute("customers", customerService.findActive());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        model.addAttribute("cart", posCartService.getCartDto(session));
        model.addAttribute("searchQuery", q != null ? q : "");
        return "pos/index";
    }

    @PostMapping("/checkout")
    public String checkout(@RequestParam PaymentMethod paymentMethod,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        Sale sale = saleService.completePosSale(posCartService.getCart(session), paymentMethod);
        posCartService.clear(session);
        redirectAttributes.addFlashAttribute("successMessage", "Sale completed: " + sale.getOrderNumber());
        return "redirect:/sales/" + sale.getId() + "/receipt";
    }
}
