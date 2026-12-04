package br.pucminas.diaw.matriculas.security;

import br.pucminas.diaw.matriculas.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey key;
    private final long expirationMs;

    public JwtService(AppProperties props) {
        this.key = Keys.hmacShaKeyFor(props.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
        this.expirationMs = props.getJwt().getExpirationMs();
    }

    public String gerarToken(String login, String role, String userId) {
        Date agora = new Date();
        Date exp = new Date(agora.getTime() + expirationMs);
        return Jwts.builder()
                .subject(login)
                .claim("role", role)
                .claim("uid", userId)
                .issuedAt(agora)
                .expiration(exp)
                .signWith(key)
                .compact();
    }

    public String extrairLogin(String token) {
        return parse(token).getSubject();
    }

    public boolean tokenValido(String token) {
        try {
            parse(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
