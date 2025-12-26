package sadnex.web.controller;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import sadnex.web.dto.OrderDto;
import sadnex.web.dto.StoreItemDto;
import sadnex.web.entity.User;
import sadnex.web.repository.UserStorage;
import sadnex.web.security.PasswordManager;
import sadnex.web.security.Secured;
import sadnex.web.security.TokenProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Path("/store")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StoreController {
    @Inject
    private UserStorage userStorage;
    @Inject
    private TokenProvider tokenProvider;

    // TODO: remove hardcode
    @GET
    public Response getStoreItems() {
        StoreItemDto storeItemDto = new StoreItemDto();
        storeItemDto.setName("Misty's pills");
        storeItemDto.setDescription("Pills from Misty to settle down the terrorist inside you.");
        storeItemDto.setPrice(500);

        List<StoreItemDto> storeItemDtoList = new ArrayList<>();
        storeItemDtoList.add(storeItemDto);

        return Response.ok(storeItemDtoList).build();
    }

    @POST
    @Path("/order")
    @Secured
    @Transactional
    public Response makeOrder(@CookieParam("ACCESS_TOKEN") String accessToken, @Valid OrderDto orderDto) {
        String username = tokenProvider.getUsernameFromToken(accessToken);
        if (username == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Couldn't get username"))
                    .build();
        }

        User user = userStorage.findByUsername(username);
        if (user == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (orderDto == null || !orderDto.getItemName().equals("Misty's pills")) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Item not found"))
                    .build();
        }

        if (user.getUserStats().getBalance() < 500) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Insufficient funds"))
                    .build();
        }

        user.getUserStats().setBalance(user.getUserStats().getBalance() - 500);

        return Response.ok().build();
    }
}
