package com.erp.erpbase.auth;

import com.erp.erpbase.auth.dto.CreateUserRequest;
import com.erp.erpbase.common.exception.BusinessException;
import com.erp.erpbase.config.AuthProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserAccountService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthProperties authProperties;

    public UserAccountService(UserAccountRepository userAccountRepository,
                              PasswordEncoder passwordEncoder,
                              AuthProperties authProperties) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authProperties = authProperties;
    }

    @Transactional
    public void ensureDefaultAdmin() {
        if (userAccountRepository.count() > 0) {
            return;
        }
        UserAccount admin = new UserAccount();
        admin.setUsername(authProperties.getUsername());
        admin.setPassword(passwordEncoder.encode(authProperties.getPassword()));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        userAccountRepository.save(admin);
    }

    public List<UserAccount> findAll() {
        return userAccountRepository.findAll();
    }

    @Transactional
    public UserAccount createUser(CreateUserRequest request) {
        if (userAccountRepository.existsByUsernameIgnoreCase(request.getUsername())) {
            throw new BusinessException("Username already exists: " + request.getUsername());
        }
        UserAccount user = new UserAccount();
        user.setUsername(request.getUsername().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setEnabled(request.isEnabled());
        return userAccountRepository.save(user);
    }

    @Transactional
    public void toggleEnabled(Long id) {
        UserAccount user = userAccountRepository.findById(id)
                .orElseThrow(() -> new BusinessException("User not found"));
        user.setEnabled(!user.isEnabled());
        userAccountRepository.save(user);
    }
}
