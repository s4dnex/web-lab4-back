package sadnex.web.filter;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;
import sadnex.web.security.Secured;
import sadnex.web.security.TokenProvider;

import java.io.IOException;
import java.security.Principal;

@Secured
@Provider
@Priority(Priorities.AUTHENTICATION)
public class JwtAuthenticationFilter implements ContainerRequestFilter {
    @Inject
    private TokenProvider tokenProvider;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        Cookie accessCookie = requestContext.getCookies().get("ACCESS_TOKEN");

        String username = null;
        if (accessCookie != null) {
            username = tokenProvider.getUsernameFromToken(accessCookie.getValue());
        }

        if (username == null) {
            requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
            return;
        }

        final String finalUsername = username;
        requestContext.setSecurityContext(new SecurityContext() {
            @Override
            public Principal getUserPrincipal() { return () -> finalUsername; }
            @Override
            public boolean isUserInRole(String role) { return true; }
            @Override
            public boolean isSecure() { return requestContext.getSecurityContext().isSecure(); }
            @Override
            public String getAuthenticationScheme() { return "Cookie"; }
        });
    }
}