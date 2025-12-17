package sadnex.web.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@ApplicationScoped
public class JjwtTokenProvider implements TokenProvider {
    private SecretKey key;
    private final long ACCESS_TOKEN_DURATION = 15;
    private final long REFRESH_TOKEN_DURATION = 1440;

    @PostConstruct
    public void init() {
        String secretString = System.getenv("JWT_SECRET");

        if (secretString == null || secretString.isEmpty()) {
            throw new RuntimeException("Environment variable JWT_SECRET is missing!");
        }

        if (secretString.length() < 32) {
            throw new RuntimeException("JWT_SECRET must be at least 32 characters long!");
        }

        this.key = Keys.hmacShaKeyFor(secretString.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(String username) {
        return createToken(username, ACCESS_TOKEN_DURATION);
    }

    public String generateRefreshToken(String username) {
        return createToken(username, REFRESH_TOKEN_DURATION);
    }

    private String createToken(String username, long minutes) {
        LocalDateTime now = LocalDateTime.now();
        Date expiryDate = Date.from(now.plusMinutes(minutes).atZone(ZoneId.systemDefault()).toInstant());

        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return claims.getSubject();
    }
}
