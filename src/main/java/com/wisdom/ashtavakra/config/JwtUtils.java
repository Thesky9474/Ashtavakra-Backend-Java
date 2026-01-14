package com.wisdom.ashtavakra.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtils {

    @Value("${wisdom.jwt.secret}")
    private String secret;

    @Value("${wisdom.jwt.expiration}")
    private Long expiration;

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token).getBody();
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // In Node.js code, the payload contained { id: user._id }.
    // We should replicate that or use standard "sub" as email/username.
    // The Node.js code: jwt.sign({ id: user._id } ...
    // So the subject of the token is likely not used as email there, but ID.
    // However, Spring Security UserDetails usually keys off "username" (email).
    // Let's stick to Spring Security standards and put email in "sub", and ID in a
    // claim "id" if needed.
    // OR, better, let's allow "id" to be extracted if we need it for `req.user.id`.

    public String generateToken(UserDetails userDetails, String userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", userId);
        return createToken(claims, userDetails.getUsername());
    }

    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private Key getSigningKey() {
        // If secret is too short, Keys.hmacShaKeyFor might fail if not properly padded
        // or hashed.
        // But for dev we assume the env var is long enough or we byte-array it.
        // Node.js is less strict. Spring Security recommends >256 bits.
        // We will assume the secret string is just a string and use bytes.
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
}
