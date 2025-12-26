package sadnex.web.controller;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import sadnex.web.dto.CredentialsDto;
import sadnex.web.dto.UserProfileDto;
import sadnex.web.dto.UserSkillsDto;
import sadnex.web.dto.UserStatusDto;
import sadnex.web.entity.User;
import sadnex.web.entity.UserSkills;
import sadnex.web.entity.UserStats;
import sadnex.web.mapper.UserMapper;
import sadnex.web.repository.UserStorage;
import sadnex.web.security.PasswordManager;
import sadnex.web.security.ResponseProvider;
import sadnex.web.security.Secured;
import sadnex.web.security.TokenProvider;
import sadnex.web.service.SkillService;

import java.util.List;
import java.util.Map;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserController {

    @Inject
    private UserStorage userStorage;
    @Inject
    private PasswordManager passwordManager;
    @Inject
    private TokenProvider tokenProvider;
    @Inject
    private ResponseProvider responseProvider;
    @Inject
    private UserMapper userMapper;
    @Inject
    private SkillService skillService;

    @POST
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

        UserStats stats = new UserStats();
        stats.setTotalXp(0);
        stats.setBalance(100);

        UserSkills skills = new UserSkills();
        skills.setEchoProtocolLevel(0);
        skills.setDataMineLevel(0);
        skills.setRealityGlitchLevel(0);
        skills.setDaemonGhostLevel(0);

        user.setUserStats(stats);
        user.setUserSkills(skills);
        stats.setUser(user);
        skills.setUser(user);

        userStorage.addUser(user);

        return responseProvider.grantAccessResponse(user.getUsername());
    }

    @GET
    @Path("/{username}")
    @Secured
    @Transactional
    public Response getUserProfile(@PathParam("username") String username,
                                   @Context SecurityContext securityContext) {
        String currentPrincipal = securityContext.getUserPrincipal().getName();
        if (!currentPrincipal.equals(username)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("error", "Access denied"))
                    .build();
        }

        User user = userStorage.findByUsername(username);
        if (user == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        UserProfileDto profile = userMapper.toUserProfileDto(user);
        return Response.ok(profile).build();
    }

    @GET
    @Path("/current")
    @Secured
    @Transactional
    public Response getCurrentUserProfile(@CookieParam("ACCESS_TOKEN") String accessToken) {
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

        UserProfileDto profile = userMapper.toUserProfileDto(user);
        return Response.ok(profile).build();
    }

    @GET
    @Path("/current/skills")
    @Secured
    @Transactional
    public Response getCurrentUserSkills(@CookieParam("ACCESS_TOKEN") String accessToken) {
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

        List<UserSkillsDto> skills = userMapper.toUserSkillsDtos(user);
        return Response.ok(skills).build();
    }

    @POST
    @Path("/current/skills")
    @Secured
    @Transactional
    public Response upgradeCurrentUserSkill(@CookieParam("ACCESS_TOKEN") String accessToken, @Valid UserSkillsDto skillDto) {
        String username = tokenProvider.getUsernameFromToken(accessToken);
        if (username == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Couldn't get username"))
                    .build();
        }

        if (userStorage.findByUsername(username) == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        User user = skillService.upgradeSkill(username, skillDto.getCode());

        List<UserSkillsDto> skills = userMapper.toUserSkillsDtos(user);
        return Response.ok(skills).build();
    }

    @POST
    @Path("/current/status")
    @Secured
    @Transactional
    public Response updateCurrentUserStatus(@CookieParam("ACCESS_TOKEN") String accessToken, @Valid UserStatusDto statusDto) {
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

        user.getUserStats().setPsycheLevel(statusDto.getPsycheLevel());
        UserProfileDto profile = userMapper.toUserProfileDto(user);

        return Response.ok(profile).build();
    }

    @POST
    @Path("/{username}")
    @Secured
    @Transactional
    public Response updateUserProfile(@PathParam("username") String username,
                                      @Valid CredentialsDto newData,
                                      @Context SecurityContext securityContext) {
        String currentPrincipal = securityContext.getUserPrincipal().getName();
        if (!currentPrincipal.equals(username)) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("error", "Access denied"))
                    .build();
        }

        User user = userStorage.findByUsername(username);
        if (user == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (newData.getPassword() != null && !newData.getPassword().isEmpty()) {
            user.setPasswordHash(passwordManager.hash(newData.getPassword()));
        }

        return Response.ok(Map.of("message", "Profile updated")).build();
    }
}