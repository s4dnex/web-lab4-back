package sadnex.web.security;

import jakarta.ws.rs.core.Response;


public interface ResponseProvider {
    public Response grantAccessResponse(String username);

    public Response revokeAccessResponse();
}
