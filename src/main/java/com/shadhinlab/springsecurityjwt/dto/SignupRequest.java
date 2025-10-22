package com.shadhinlab.springsecurityjwt.dto;

import com.shadhinlab.springsecurityjwt.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignupRequest(
        @Email @NotBlank String email,
        @NotBlank @Size(min = 8, message = "Password must be at least 8 chars") String password,
        @NotBlank String firstName,
        @NotBlank String lastName,
        Role role // optional; default USER server-side if null
) {}
