package sadnex.web.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;

import java.util.Map;

@ApplicationScoped
public class JaxRsResponseProvider implements ResponseProvider {
    @Inject
    private TokenProvider tokenProvider;

    private static final String REFRESH_PATH = "/api/session/tokens";

    public Response grantAccessResponse(String username) {
        String accessToken = tokenProvider.generateAccessToken(username);
        String refreshToken = tokenProvider.generateRefreshToken(username);

        NewCookie accessCookie = new NewCookie.Builder("ACCESS_TOKEN")
                .value(accessToken)
                .path("/")
                .httpOnly(true)
                .secure(false) // true for HTTPS
                .maxAge(15 * 60)
                .build();

        NewCookie refreshCookie = new NewCookie.Builder("REFRESH_TOKEN")
                .value(refreshToken)
                .path(REFRESH_PATH)
                .httpOnly(true)
                .secure(false) // true for HTTPS
                .maxAge(24 * 60 * 60)
                .build();

        return Response.ok(Map.of("message", "Authenticated", "username", username))
                .cookie(accessCookie, refreshCookie)
                .build();
    }

    public Response revokeAccessResponse() {
        NewCookie accessCookie = new NewCookie.Builder("ACCESS_TOKEN")
                .value("")
                .path("/")
                .maxAge(0)
                .build();

        NewCookie refreshCookie = new NewCookie.Builder("REFRESH_TOKEN")
                .value("")
                .path(REFRESH_PATH)
                .maxAge(0)
                .build();

        return Response.ok(Map.of("message", "Session destroyed"))
                .cookie(accessCookie, refreshCookie)
                .build();
    }
}
