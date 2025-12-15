package sadnex.web.controller;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import sadnex.web.dto.CredentialsDto;
import sadnex.web.entity.User;
import sadnex.web.repository.UserStorage;
import sadnex.web.security.PasswordManager;
import sadnex.web.security.TokenProvider;

import java.util.Map;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthController {

    @Inject
    private UserStorage userStorage;
    @Inject
    private PasswordManager passwordManager;
    @Inject
    private TokenProvider tokenProvider;

    @POST
    @Path("/login")
    public Response login(@Valid CredentialsDto credentials) {
        User user = userStorage.findByUsername(credentials.getUsername());

        if (user == null || !passwordManager.check(credentials.getPassword(), user.getPasswordHash())) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "Invalid login or password"))
                    .build();
        }

        return createAuthResponse(credentials.getUsername());
    }

    @POST
    @Path("/register")
    @Transactional
    public Response register(@Valid CredentialsDto credentials) {
        if (userStorage.exists(credentials.getUsername())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("error", "User already exists"))
                    .build();
        }

        User user = new User();
        user.setUsername(credentials.getUsername());
        user.setPasswordHash(passwordManager.hash(credentials.getPassword()));
        userStorage.addUser(user);

        return createAuthResponse(credentials.getUsername());
    }

    @POST
    @Path("/logout")
    public Response logout() {
        NewCookie accessCookie = new NewCookie.Builder("ACCESS_TOKEN").value("").path("/").maxAge(0).build();
        NewCookie refreshCookie = new NewCookie.Builder("REFRESH_TOKEN").value("").path("/api/auth/refresh").maxAge(0).build();

        return Response.ok(Map.of("message", "Logged out"))
                .cookie(accessCookie, refreshCookie)
                .build();
    }

    @POST
    @Path("/refresh")
    public Response refresh(@CookieParam("REFRESH_TOKEN") String refreshToken) {
        if (refreshToken == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "Refresh token missing"))
                    .build();
        }

        String username = tokenProvider.getUsernameFromToken(refreshToken);
        if (username == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "Invalid refresh token"))
                    .build();
        }
        return createAuthResponse(username);
    }

    private Response createAuthResponse(String username) {
        String accessToken = tokenProvider.generateAccessToken(username);
        String refreshToken = tokenProvider.generateRefreshToken(username);

        NewCookie accessCookie = new NewCookie.Builder("ACCESS_TOKEN")
                .value(accessToken)
                .path("/")
                .httpOnly(true)
                .secure(false) // TODO: HTTP mode, true for HTTPS
                .maxAge(15 * 60)
                .build();

        NewCookie refreshCookie = new NewCookie.Builder("REFRESH_TOKEN")
                .value(refreshToken)
                .path("/api/auth/refresh")
                .httpOnly(true)
                .secure(false) // TODO: HTTP mode, true for HTTPS
                .maxAge(24 * 60 * 60)
                .build();

        return Response.ok(Map.of("message", "Auth successful"))
                .cookie(accessCookie, refreshCookie)
                .build();
    }
}