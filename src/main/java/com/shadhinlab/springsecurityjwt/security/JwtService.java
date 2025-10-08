package com.shadhinlab.springsecurityjwt.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    private final SecretKey key;

    private final long accessMs;
    private final long refreshMs;


    public JwtService(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.access-ttl}") Duration accessTtl,
            @Value("${security.jwt.refresh-ttl}") Duration refreshTtl) {

        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.accessMs = accessTtl.toMillis();
        this.refreshMs = refreshTtl.toMillis();
    }

    public String generateAccessToken(UserDetails user) {
        return buildToken(user.getUsername(), Map.of("typ", "access"), accessMs);
    }

    public String generateRefreshToken(UserDetails user) {
        return buildToken(user.getUsername(), Map.of("typ", "refresh"), refreshMs);
    }

    private String buildToken(String subject, Map<String, Object> claims, long ttlMs) {
        var now = Instant.now();
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusMillis(ttlMs)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(parse(token).getBody());
    }

    public boolean isTokenValid(String token, UserDetails user) {
        final var username = extractUsername(token);
        return username.equals(user.getUsername()) && !isExpired(token);
    }

    public boolean isAccessToken(String token) {
        return "access".equals(extractClaim(token, c -> (String) c.get("typ")));
    }

    public boolean isRefreshToken(String token) {
        return "refresh".equals(extractClaim(token, c -> (String) c.get("typ")));
    }

    private boolean isExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private Jws<Claims> parse(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
    }
}
