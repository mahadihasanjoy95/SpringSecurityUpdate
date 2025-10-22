package com.shadhinlab.springsecurityjwt.security;

import com.shadhinlab.springsecurityjwt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

// security/CustomUserDetailsService.java
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var u = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        var auths = List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()));
        return new CustomPrincipal(u.getId(), u.getEmail(), u.getPassword(), auths); // <-- pass encoded pwd
    }
}


