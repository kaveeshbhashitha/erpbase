package com.erp.erpbase.common.web;

import com.erp.erpbase.common.exception.BusinessException;
import com.erp.erpbase.common.exception.InsufficientStockException;
import com.erp.erpbase.common.exception.ProductNotFoundException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    public String handleProductNotFound(ProductNotFoundException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "error/not-found";
    }

    @ExceptionHandler({InsufficientStockException.class, BusinessException.class})
    public String handleBusinessErrors(RuntimeException ex, RedirectAttributes redirectAttributes,
                                       jakarta.servlet.http.HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        if (request.getRequestURI().startsWith("/admin")) {
            return "redirect:/admin/users/new";
        }
        return "redirect:/pos";
    }
}
