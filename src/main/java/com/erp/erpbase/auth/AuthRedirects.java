package com.erp.erpbase.auth;

public final class AuthRedirects {

    private AuthRedirects() {
    }

    public static String homeForRole(Role role) {
        return switch (role) {
            case POS_USER -> "/pos";
            case ERP_OWNER, GENERAL_USER, ADMIN -> "/";
        };
    }
}
