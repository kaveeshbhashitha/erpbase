package com.erp.erpbase.auth;

import com.erp.erpbase.auth.dto.CreateUserRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserAccountService userAccountService;

    public AdminUserController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("activePage", "admin-users");
        model.addAttribute("users", userAccountService.findAll());
        return "admin/users/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("activePage", "admin-users");
        model.addAttribute("userForm", new CreateUserRequest());
        model.addAttribute("roles", Role.values());
        return "admin/users/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("userForm") CreateUserRequest userForm,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", "admin-users");
            model.addAttribute("roles", Role.values());
            return "admin/users/form";
        }
        userAccountService.createUser(userForm);
        redirectAttributes.addFlashAttribute("successMessage", "User created successfully");
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userAccountService.toggleEnabled(id);
        redirectAttributes.addFlashAttribute("successMessage", "User status updated");
        return "redirect:/admin/users";
    }
}
