package com.collaborative.whiteboard.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Resolves the current { AccountPrincipal} from the security context (REST after JWT filter, STOMP after channel interceptor).
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Optional<AccountPrincipal> currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return Optional.empty();
        }
        Object p = auth.getPrincipal();
        if (p instanceof AccountPrincipal ap) {
            return Optional.of(ap);
        }
        return Optional.empty();
    }

    public static AccountPrincipal requireCurrentUser() {
        return currentUser().orElseThrow(() -> new IllegalStateException("Not authenticated"));
    }
}
