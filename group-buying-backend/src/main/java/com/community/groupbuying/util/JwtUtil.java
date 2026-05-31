package com.community.groupbuying.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(Long userId, List<String> roles) {
        String rolesStr = String.join(",", roles);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("roles", rolesStr)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return Long.parseLong(claims.getSubject());
    }

    public List<String> getRolesFromToken(String token) {
        Claims claims = parseToken(token);
        // 新格式: "roles" = "USER,LEADER"
        String rolesStr = claims.get("roles", String.class);
        if (rolesStr != null && !rolesStr.isEmpty()) {
            return Arrays.asList(rolesStr.split(","));
        }
        // 兼容旧格式: "role" = "USER"
        String singleRole = claims.get("role", String.class);
        if (singleRole != null && !singleRole.isEmpty()) {
            return Arrays.asList(singleRole.split(","));
        }
        return List.of("USER");
    }

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
