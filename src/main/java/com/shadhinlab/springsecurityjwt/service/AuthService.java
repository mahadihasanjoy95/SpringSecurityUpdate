package com.shadhinlab.springsecurityjwt.service;


import com.shadhinlab.springsecurityjwt.dto.AuthRequest;
import com.shadhinlab.springsecurityjwt.dto.AuthResponse;
import com.shadhinlab.springsecurityjwt.dto.RefreshTokenRequest;
import com.shadhinlab.springsecurityjwt.dto.SignupRequest;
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

    public AuthResponse signup(SignupRequest req) {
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

        return new AuthResponse(jwtService.generateAccessToken(springUser),
                jwtService.generateRefreshToken(springUser));
    }

    public AuthResponse login(AuthRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        // Load fresh user details (AuthenticationManager already validated password)
        UserDetails user = org.springframework.security.core.userdetails.User
                .withUsername(req.email())
                .password("N/A")
                .roles(userRepository.findByEmail(req.email()).orElseThrow().getRole().name())
                .build();

        return new AuthResponse(jwtService.generateAccessToken(user),
                jwtService.generateRefreshToken(user));
    }

    public AuthResponse refresh(RefreshTokenRequest req) {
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
        return new AuthResponse(jwtService.generateAccessToken(user),
                jwtService.generateRefreshToken(user));
    }
}

