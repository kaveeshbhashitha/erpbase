package com.erp.erpbase.config;

import com.erp.erpbase.auth.UserAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(0)
public class AuthDataInitializer implements CommandLineRunner {

    private final UserAccountService userAccountService;

    public AuthDataInitializer(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @Override
    public void run(String... args) {
        userAccountService.ensureDefaultAdmin();
    }
}
