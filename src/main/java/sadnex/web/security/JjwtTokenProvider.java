package sadnex.web.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.enterprise.context.ApplicationScoped;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@ApplicationScoped
public class JjwtTokenProvider implements TokenProvider {
    private final SecretKey key = Jwts.SIG.HS256.key().build();
    private final long ACCESS_TOKEN_DURATION = 15;
    private final long REFRESH_TOKEN_DURATION = 1440;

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
