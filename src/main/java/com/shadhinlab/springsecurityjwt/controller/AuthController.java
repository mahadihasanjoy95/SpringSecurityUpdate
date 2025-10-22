// src/main/java/com/shadhinlab/springsecurityjwt/controller/AuthController.java
package com.shadhinlab.springsecurityjwt.controller;

import com.shadhinlab.springsecurityjwt.dto.CommonResponse;
import com.shadhinlab.springsecurityjwt.dto.*;
import com.shadhinlab.springsecurityjwt.security.CustomPrincipal;
import com.shadhinlab.springsecurityjwt.service.AdminService;
import com.shadhinlab.springsecurityjwt.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AdminService adminService;

    @Operation(summary = "Sign up", description = "Create a new user and return access/refresh tokens.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Created",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AuthTokensDto.class))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = "application/json"))
    })
    @PostMapping("/auth/signup")
    public ResponseEntity<CommonResponse<AuthTokensDto>> signup(@Valid @RequestBody SignupRequest request,
                                                                HttpServletRequest http) {
        var tokens = authService.signup(request); // adapt to return AuthTokensDto or map here
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CommonResponse.ok(tokens, "User created", http.getRequestURI()));
    }

    @Operation(summary = "Login", description = "Authenticate and return new tokens.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK",
                    content = @Content(schema = @Schema(implementation = AuthTokensDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping("/auth/login")
    public ResponseEntity<CommonResponse<AuthTokensDto>> login(@Valid @RequestBody AuthRequest request,
                                                               HttpServletRequest http) {
        var tokens = authService.login(request);
        return ResponseEntity.ok(CommonResponse.ok(tokens, "Logged in", http.getRequestURI()));
    }

    @Operation(summary = "Refresh token", description = "Exchange refresh token for a new access token.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK",
                    content = @Content(schema = @Schema(implementation = AuthTokensDto.class))),
            @ApiResponse(responseCode = "401", description = "Invalid/expired refresh token")
    })
    @PostMapping("/auth/refresh")
    public ResponseEntity<CommonResponse<AuthTokensDto>> refresh(@Valid @RequestBody RefreshTokenRequest request,
                                                                 HttpServletRequest http) {
        var tokens = authService.refresh(request);
        return ResponseEntity.ok(CommonResponse.ok(tokens, "Refreshed", http.getRequestURI()));
    }

    @Operation(summary = "Current user", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/me")
    public ResponseEntity<CommonResponse<Map<String,Object>>> me(@AuthenticationPrincipal CustomPrincipal me,
                                                                 HttpServletRequest http) {
        // remove heavy calls from /me; keep it light
        var body = Map.of("id", me.id(), "email", me.email(), "roles", me.getAuthorities());
        return ResponseEntity.ok(CommonResponse.ok(body, "OK", http.getRequestURI()));
    }

    @Operation(summary = "Admin only", security = @SecurityRequirement(name = "bearerAuth"))
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/only")
    public ResponseEntity<CommonResponse<String>> adminOnly(HttpServletRequest http) {
        return ResponseEntity.ok(CommonResponse.ok("Hello, admin!", "OK", http.getRequestURI()));
    }
}
