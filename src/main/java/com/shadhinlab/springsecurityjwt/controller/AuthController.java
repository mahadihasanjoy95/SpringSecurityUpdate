package com.shadhinlab.springsecurityjwt.controller;


import com.shadhinlab.springsecurityjwt.dto.AuthRequest;
import com.shadhinlab.springsecurityjwt.dto.AuthResponse;
import com.shadhinlab.springsecurityjwt.dto.RefreshTokenRequest;
import com.shadhinlab.springsecurityjwt.dto.SignupRequest;
import com.shadhinlab.springsecurityjwt.security.CustomPrincipal;
import com.shadhinlab.springsecurityjwt.service.AdminService;
import com.shadhinlab.springsecurityjwt.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AdminService adminService;

    @PostMapping("/auth/signup")
    public ResponseEntity<AuthResponse> signup(@RequestBody SignupRequest request) {
        return ResponseEntity.ok(authService.signup(request));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    // test endpoints
    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal CustomPrincipal hello) {
        adminService.findAllUsers();
        return ResponseEntity.ok(Map.of("id", hello.id(), "email", hello.email(), "roles", hello.getAuthorities()));
    }


    @GetMapping("/admin/only")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> adminOnly() { return ResponseEntity.ok("Hello, admin!"); }
}
