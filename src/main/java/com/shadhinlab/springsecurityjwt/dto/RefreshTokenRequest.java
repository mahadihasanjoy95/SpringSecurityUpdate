// src/main/java/com/shadhinlab/springsecurityjwt/dto/RefreshTokenRequest.java
package com.shadhinlab.springsecurityjwt.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(@NotBlank String refreshToken) {}
