package com.shadhinlab.springsecurityjwt.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

// security/CurrentUserService.java
@Component
public class CurrentUserService {
    public Optional<CustomPrincipal> get() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomPrincipal p)) return Optional.empty();
        return Optional.of(p);
    }
    public Optional<Long> id()   { return get().map(CustomPrincipal::id); }
    public Optional<String> email(){ return get().map(CustomPrincipal::email); }
}

