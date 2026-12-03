package org.bytefly.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {

    public AuthenticatedUser require() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof AuthenticatedUser user) {
            return user;
        }
        throw new IllegalStateException("未认证");
    }

    public Long id() {
        return require().id();
    }

    public boolean hasRole(String role) {
        return require().roles().contains(role);
    }
}
