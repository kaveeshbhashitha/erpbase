package com.erp.erpbase.auth.dto;

import com.erp.erpbase.auth.Role;

public class LoginResponse {

    private String token;
    private String username;
    private Role role;
    private String redirectUrl;

    public LoginResponse(String token, String username, Role role, String redirectUrl) {
        this.token = token;
        this.username = username;
        this.role = role;
        this.redirectUrl = redirectUrl;
    }

    public String getToken() {
        return token;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }
}
