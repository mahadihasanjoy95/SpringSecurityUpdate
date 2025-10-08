package com.shadhinlab.springsecurityjwt.security;


import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.List;

public record CustomPrincipal(
        Long id,
        String email,
        Collection<? extends GrantedAuthority> authorities
) implements org.springframework.security.core.userdetails.UserDetails {

    @Override public String getUsername() { return email; }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities; // <-- return the field, not List.of()
    }

    @Override public String getPassword() { return ""; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
