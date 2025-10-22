package com.shadhinlab.springsecurityjwt.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AuthTokens")
public record AuthTokensDto(
        @Schema(example = "eyJhbGciOi...") String accessToken,
        @Schema(example = "eyJhbGciOi...") String refreshToken,
        @Schema(example = "Bearer") String tokenType
) {}
