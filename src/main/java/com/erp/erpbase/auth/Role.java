package com.erp.erpbase.auth;

public enum Role {
    POS_USER,
    ERP_OWNER,
    GENERAL_USER,
    ADMIN;

    public String authority() {
        return "ROLE_" + name();
    }
}
