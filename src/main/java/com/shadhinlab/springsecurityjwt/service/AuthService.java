package com.shadhinlab.springsecurityjwt.service;


import com.shadhinlab.springsecurityjwt.dto.*;
import com.shadhinlab.springsecurityjwt.entity.Role;
import com.shadhinlab.springsecurityjwt.entity.User;
import com.shadhinlab.springsecurityjwt.repository.UserRepository;
import com.shadhinlab.springsecurityjwt.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthTokensDto signup(SignupRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Email already in use");
        }
        var role = req.role() != null ? req.role() : Role.USER;
        var user = User.builder()
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))
                .firstName(req.firstName())
                .lastName(req.lastName())
                .role(role)
                .enabled(true)
                .build();
        userRepository.save(user);

        var springUser = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();

        var accessToken = jwtService.generateAccessToken(springUser);
        var refreshToken = jwtService.generateRefreshToken(springUser);
        return new AuthTokensDto(accessToken, refreshToken,"Bearer");
    }

    public AuthTokensDto login(AuthRequest req) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        } catch (Exception e) {
            System.err.println("Exception::: " + e.getMessage() + "Here");
            throw new DisabledException("User disabled", e);
        }
        // Load fresh user details (AuthenticationManager already validated password)
        UserDetails user = org.springframework.security.core.userdetails.User
                .withUsername(req.email())
                .password("N/A")
                .roles(userRepository.findByEmail(req.email()).orElseThrow().getRole().name())
                .build();

        return new AuthTokensDto(jwtService.generateAccessToken(user),jwtService.generateRefreshToken(user),"Bearer"  );
    }

    public AuthTokensDto refresh(RefreshTokenRequest req) {
        var token = req.refreshToken();
        if (!jwtService.isRefreshToken(token)) {
            throw new BadCredentialsException("Not a refresh token");
        }
        var username = jwtService.extractUsername(token);
        var dbUser = userRepository.findByEmail(username).orElseThrow();
        var user = org.springframework.security.core.userdetails.User
                .withUsername(dbUser.getEmail())
                .password(dbUser.getPassword())
                .roles(dbUser.getRole().name())
                .build();
        if (!jwtService.isTokenValid(token, user)) {
            throw new BadCredentialsException("Invalid refresh token");
        }
        return new AuthTokensDto(jwtService.generateAccessToken(user),
                jwtService.generateRefreshToken(user), "Bearer");
    }
}

