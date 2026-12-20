package NP_FYP.EquipSync.security;

import NP_FYP.EquipSync.Role.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Component
@Slf4j
public class JwtUtils {
    private final String jwtSecret;
    private final long jwtExpirationMs;
    private final String jwtCookieName;

    // constructor injection
    public JwtUtils(
            @Value("${jwt.secret}") String jwtSecret,
            @Value("${jwt.expirationMs}") long jwtExpirationMs,
            @Value("${jwt.cookieName}") String jwtCookieName) {
        this.jwtSecret = jwtSecret;
        this.jwtExpirationMs = jwtExpirationMs;
        this.jwtCookieName = jwtCookieName;
    }

    // Generates a signed JWT containing only the user's email as subject; roles are loaded live from DB
    public String generateToken(String email, Set<Role> roles) {
        // Key key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));

        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(this.getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // Extracts the user's email (subject) from a signed JWT
    public String getEmailFromToken(String token) {
        return Jwts.parser()
                .verifyWith(this.getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    // Validates the token's signature, structure, and expiration
    public boolean validateToken(String token) {
        try {
            //SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            Jwts.parser()
                    .verifyWith(this.getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            //log.warn("JWT rejected: {}", e.getMessage());   // add this (it logs no token)
            return false;
        }
    }

    // Reads the JWT from the configured HttpOnly cookie first, falling back to the Authorization Bearer header
    public String parseJwt(HttpServletRequest request) {
        // 1. Try extracting from HttpOnly cookie first
        String cookieJwt = this.getJwtFromCookie(request);
        if (cookieJwt != null && !cookieJwt.isBlank()) {
            return cookieJwt;
        }

        // 2. Fallback to Extract token from Authorization Header: Bearer token
        String headerAuth = request.getHeader("Authorization");
        if (headerAuth != null && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }
        return null;
    }

    // Retrieves the raw JWT string from the HttpOnly cookie if present
    public String getJwtFromCookie(HttpServletRequest request) {

        Cookie cookie = WebUtils.getCookie(request, jwtCookieName);
        if (cookie != null) {
            // cookie.getValue() will get the real token eyJHbG...
            return cookie.getValue();
        }
        return null;
    }

    // Builds the HMAC signing key from the configured secret
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }
}
