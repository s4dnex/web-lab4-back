package sadnex.web.controller;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import sadnex.web.dto.CredentialsDto;
import sadnex.web.entity.User;
import sadnex.web.repository.UserStorage;
import sadnex.web.security.PasswordManager;
import sadnex.web.security.ResponseProvider;
import sadnex.web.security.TokenProvider;

import java.util.Map;

@Path("/session")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SessionController {
    @Inject
    private UserStorage userStorage;
    @Inject
    private PasswordManager passwordManager;
    @Inject
    private TokenProvider tokenProvider;
    @Inject
    private ResponseProvider responseProvider;

    @POST
    public Response login(@Valid CredentialsDto credentials) {
        User user = userStorage.findByUsername(credentials.getUsername());

        if (user == null || !passwordManager.check(credentials.getPassword(), user.getPasswordHash())) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "Invalid login or password"))
                    .build();
        }

        return responseProvider.grantAccessResponse(credentials.getUsername());
    }


    @DELETE
    public Response logout() {
        return responseProvider.revokeAccessResponse();
    }


    @POST
    @Path("/tokens")
    public Response refreshSession(@CookieParam("REFRESH_TOKEN") String refreshToken) {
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

        return responseProvider.grantAccessResponse(username);
    }
}
