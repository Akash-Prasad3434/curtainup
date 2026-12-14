package com.cfs.BMS.config;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

public final class AuthUtil {

    private AuthUtil() {}

    public static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }

    public static boolean isAdmin(Jwt jwt) {
        return "ADMIN".equals(jwt.getClaimAsString("role"));
    }

    // allow only the owner of the data, or an admin
    public static void requireSelfOrAdmin(Jwt jwt, Long ownerId) {
        if (!isAdmin(jwt) && !userId(jwt).equals(ownerId)) {
            throw new AccessDeniedException("You can only access your own data");
        }
    }
}
