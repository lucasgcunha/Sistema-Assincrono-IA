package br.edu.qa.gateway.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey key;
    private final Duration ttl;

    public JwtService(@Value("${app.jwt-secret}") String secret,
                      @Value("${app.jwt-expiration-minutes}") long minutes) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.ttl = Duration.ofMinutes(minutes);
    }

    public String gerar(Long userId, String email) {
        Date agora = new Date();
        return Jwts.builder().subject(String.valueOf(userId)).claim("email", email)
                .issuedAt(agora).expiration(new Date(agora.getTime() + ttl.toMillis()))
                .signWith(key).compact();
    }

    /** Retorna o userId ou lanca excecao se o token for invalido/expirado. */
    public Long validar(String token) {
        var claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return Long.valueOf(claims.getSubject());
    }
}
