package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.config.security;

import lombok.NoArgsConstructor;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class Roles {
    private static final String ADMIN = "ADMIN_PSICOINNER";
    private static final String USUARIO = "USER_PSICOINNER";
    private static final String PSICOLOGO = "PSICO_PSICOINNER";

    protected static final String[] ALL = {ADMIN, USUARIO, PSICOLOGO};

    public static String getAdminRole() {
        return ADMIN;
    }

    public static String getTempRole() {return USUARIO;}
    public static String getClientRole() {
        return PSICOLOGO;
    }
    public static String[] getAllRoles() {
        return new String[]{ADMIN, USUARIO, PSICOLOGO};
    }
}
