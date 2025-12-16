package com.ecommerce.applicationservice.security;



import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.*;
import java.util.stream.Stream;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    private Key getSignKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // ✅ Extract username (subject)
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public Optional<UUID> extractUserId(String token) {
        try {
            Claims claims = parseClaims(token);
            return Stream.of("userId", "user_id", "uid", "sub")
                    .map(claims::get)
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .map(this::tryParseUuid)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .findFirst();
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public List<String> extractRoles(String token) {
        try {
            Claims claims = parseClaims(token);
            Object raw = claims.get("roles");

            if (raw instanceof List<?> list) {
                return list.stream()
                        .filter(item -> item instanceof Map)
                        .map(item -> (Map<String, Object>) item)
                        .map(map -> map.get("authority"))           // extract ROLE_ADMIN
                        .filter(Objects::nonNull)
                        .map(Object::toString)
                        .toList();
            }

            // fallback if roles come as ["ADMIN", "USER"]
            if (raw instanceof Collection<?> collection) {
                return collection.stream()
                        .map(Object::toString)
                        .toList();
            }

            // fallback if single string
            if (raw instanceof String s) {
                return List.of(s);
            }

            return List.of();
        } catch (Exception e) {
            return List.of();
        }
    }

    // ✅ Extract expiration date
    private Date extractExpiration(String token) {
        return parseClaims(token).getExpiration();
    }

    // ✅ Check if token is expired
    public boolean isTokenExpired(String token) {
        Date expiration = extractExpiration(token);
        return expiration.before(new Date());
    }

    // ✅ Validate overall token integrity
    public boolean isTokenValid(String token) {
        try {
            extractUsername(token); // verifies signature
            return !isTokenExpired(token);
        } catch (ExpiredJwtException e) {
            System.out.println("Token expired: " + e.getMessage());
            return false;
        } catch (JwtException e) {
            System.out.println("Invalid token: " + e.getMessage());
            return false;
        }
    }

    private Optional<UUID> tryParseUuid(String candidate) {
        try {
            return Optional.of(UUID.fromString(candidate));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
