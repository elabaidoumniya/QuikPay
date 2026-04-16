package oi.hamadeni.quikpay.service;

import io.jsonwebtoken.*;
        import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import oi.hamadeni.quikpay.enums.Role;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * Service JWT — génère et valide les access tokens (15 min)
 * et les refresh tokens (7 jours).
 *
 * Utilise HMAC-SHA256 avec une clé secrète configurable
 * via la variable d'environnement JWT_SECRET.
 */
@Singleton
@Startup
public class JwtService {

    // ── Durées ────────────────────────────────────────────────
    public static final long ACCESS_TOKEN_MS  = 15L * 60 * 1000;        // 15 minutes
    public static final long REFRESH_TOKEN_MS = 7L * 24 * 60 * 60 * 1000; // 7 jours

    // ── Noms des cookies ──────────────────────────────────────
    public static final String ACCESS_COOKIE  = "qp_access";
    public static final String REFRESH_COOKIE = "qp_refresh";

    private SecretKey secretKey;

    @PostConstruct
    void init() {
        // En production : charger depuis variable d'env ou Vault
        String secret = System.getenv("JWT_SECRET");
        if (secret == null || secret.length() < 32) {
            // Fallback dev — NE PAS utiliser en production
            secret = "QuikPayDevSecret2026!ChangeThisInProd!!";
        }
        secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // ─────────────────────────────────────────────────────────
    // GÉNÉRATION
    // ─────────────────────────────────────────────────────────

    /**
     * Génère un access token JWT (courte durée : 15 min).
     * Contient : userId, email, role.
     */
    public String genererAccessToken(Long userId, String email, Role role) {
        Date now = new Date();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(String.valueOf(userId))
                .claim("email", email)
                .claim("role", role.name())
                .claim("type", "access")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + ACCESS_TOKEN_MS))
                .signWith(secretKey)
                .compact();
    }

    /**
     * Génère un refresh token JWT (longue durée : 7 jours).
     * Contient uniquement userId — minimaliste pour limiter l'exposition.
     */
    public String genererRefreshToken(Long userId) {
        Date now = new Date();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(String.valueOf(userId))
                .claim("type", "refresh")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + REFRESH_TOKEN_MS))
                .signWith(secretKey)
                .compact();
    }

    // ─────────────────────────────────────────────────────────
    // VALIDATION
    // ─────────────────────────────────────────────────────────

    /**
     * Valide un token et retourne ses claims.
     * Lance une JwtException si invalide ou expiré.
     */
    public Claims valider(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Vérifie si un token est valide sans lancer d'exception.
     */
    public boolean estValide(String token) {
        try {
            valider(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Vérifie qu'un token est bien de type "access".
     */
    public boolean estAccessToken(String token) {
        try {
            Claims c = valider(token);
            return "access".equals(c.get("type", String.class));
        } catch (JwtException e) {
            return false;
        }
    }

    /**
     * Vérifie qu'un token est bien de type "refresh".
     */
    public boolean estRefreshToken(String token) {
        try {
            Claims c = valider(token);
            return "refresh".equals(c.get("type", String.class));
        } catch (JwtException e) {
            return false;
        }
    }

    // ─────────────────────────────────────────────────────────
    // EXTRACTION
    // ─────────────────────────────────────────────────────────

    public Long extraireUserId(String token) {
        return Long.parseLong(valider(token).getSubject());
    }

    public String extraireEmail(String token) {
        return valider(token).get("email", String.class);
    }

    public Role extraireRole(String token) {
        String roleStr = valider(token).get("role", String.class);
        return Role.valueOf(roleStr);
    }

    /**
     * Retourne le temps restant en millisecondes avant expiration.
     * Retourne 0 si déjà expiré.
     */
    public long tempsRestantMs(String token) {
        try {
            Date exp = valider(token).getExpiration();
            long diff = exp.getTime() - System.currentTimeMillis();
            return Math.max(0, diff);
        } catch (JwtException e) {
            return 0;
        }
    }
    // Ajoutez cette méthode dans JwtService.java
    public String genererToken() {
        return UUID.randomUUID().toString();
    }
}