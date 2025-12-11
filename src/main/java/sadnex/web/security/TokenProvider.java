package sadnex.web.security;

public interface TokenProvider {
    public String generateAccessToken(String username);

    public String generateRefreshToken(String username);

    public boolean validateToken(String token);

    public String getUsernameFromToken(String token);
}
