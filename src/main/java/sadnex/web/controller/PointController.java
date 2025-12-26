package sadnex.web.controller;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import sadnex.web.dto.PointDto;
import sadnex.web.entity.Point;
import sadnex.web.security.Secured;
import sadnex.web.service.PointService;

import java.util.List;

@Path("/points")
@Secured
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PointController {

    @Inject
    private PointService pointService;

    @Context
    private SecurityContext securityContext;

    @POST
    public Response checkPoint(@Valid PointDto dto) {
        String username = securityContext.getUserPrincipal().getName();
        List<Point> result = pointService.processPointRequest(dto, username);
        return Response.ok(result).build();
    }

    @GET
    public Response getPoints() {
        String username = securityContext.getUserPrincipal().getName();
        List<Point> points = pointService.getPoints(username);
        return Response.ok(points).build();
    }
}