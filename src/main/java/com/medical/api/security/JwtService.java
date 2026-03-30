package com.medical.api.security;

import com.medical.api.domain.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class JwtService { // gera token, lê token, valida token

    @Value("${api.security.token.secret}") // application.properties para assinar o token
    private String secret;

    public String generateToken(Usuario usuario) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); // gera o token

        return Jwts.builder() // monta o token
                .subject(usuario.getEmail()) // identifica o usuário
                .claim("role", usuario.getRole().name()) // adiciona info extra no token
                .issuedAt(Date.from(Instant.now())) // quando foi criado
                .expiration(Date.from(Instant.now().plus(8, ChronoUnit.HOURS))) // expiração do token
                .signWith(key) // assinatura do token (garante que não foi alterado)
                .compact(); // gera a string JWT final
    }

    public String extractEmail(String token) {
        return extractClaims(token).getSubject();
    }

    public boolean isTokenValid(String token, Usuario usuario) {
        String email = extractEmail(token);
        return email.equals(usuario.getEmail()) && !isTokenExpired(token); // email bate e token não expirado
    }

    private Claims extractClaims(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); // recria a chave
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private boolean isTokenExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }
}