package com.techstore.security;

import com.techstore.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;
import javax.crypto.SecretKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Cria e valida os tokens JWT. O token é assinado com HMAC-SHA256: se alguém alterar
 * qualquer parte dele (por exemplo, trocar o papel USER por ADMIN), a assinatura deixa de bater.
 */
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    private final SecretKey chave;
    private final long expiracaoMinutos;

    public JwtService(@Value("${app.jwt.secret:}") String secret,
                      @Value("${app.jwt.expiracao-minutos:120}") long expiracaoMinutos) {
        this.chave = criarChave(secret);
        this.expiracaoMinutos = expiracaoMinutos;
    }

    private static SecretKey criarChave(String secret) {
        if (secret == null || secret.isBlank()) {
            log.warn("JWT_SECRET não configurada: usando uma chave aleatória temporária. "
                    + "Os tokens deixam de valer a cada reinicialização. Defina JWT_SECRET em produção.");
            byte[] aleatoria = new byte[32];
            new SecureRandom().nextBytes(aleatoria);
            return Keys.hmacShaKeyFor(aleatoria);
        }
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET precisa ter pelo menos 32 caracteres.");
        }
        return Keys.hmacShaKeyFor(bytes);
    }

    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        return Jwts.builder()
                .subject(usuario.getEmail())
                .claim("papel", usuario.getPapel().name())
                .issuedAt(Date.from(agora))
                .expiration(Date.from(agora.plus(expiracaoMinutos, ChronoUnit.MINUTES)))
                .signWith(chave)
                .compact();
    }

    /** Devolve o conteúdo do token se ele for autêntico e não estiver expirado; senão, vazio. */
    public Optional<Claims> validar(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(chave)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return Optional.of(claims);
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    public long getExpiracaoSegundos() {
        return expiracaoMinutos * 60;
    }
}
