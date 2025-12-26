package sadnex.web.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import sadnex.web.dto.PointDto;
import sadnex.web.entity.Point;
import sadnex.web.entity.User;
import sadnex.web.entity.UserSkills;
import sadnex.web.repository.PointStorage;
import sadnex.web.repository.UserStorage;
import sadnex.web.util.HitChecker;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Stateless
public class StandardPointService implements PointService {
    @Inject
    private PointStorage pointStorage;

    @Inject
    private UserStorage userStorage;

    @Inject
    private HitChecker hitChecker;

    @Inject
    private UserService userService;

    private final Random random = new Random();

    @Override
    public List<Point> processPointRequest(PointDto pointDto, String username) {
        User user = userStorage.findByUsername(username);
        UserSkills skills = user.getUserSkills();

        List<Point> result = new ArrayList<>();

        // ECHO PROTOCOL (multi-shot)
        int shots = 1 + skills.getEchoProtocolLevel();

        for (int i = 0; i < shots; i++) {
            BigDecimal spreadX = (i == 0) ? pointDto.getX() : pointDto.getX().add(BigDecimal.valueOf((random.nextDouble() - 0.5) * 0.25).multiply(new BigDecimal(pointDto.getR())));
            BigDecimal spreadY = (i == 0) ? pointDto.getY() : pointDto.getY().add(BigDecimal.valueOf((random.nextDouble() - 0.5) * 0.25).multiply(new BigDecimal(pointDto.getR())));

            PointDto currentShot = new PointDto(spreadX, spreadY, pointDto.getR());
            Point point = addPoint(currentShot, user);

            result.add(point);
        }

        return result;
    }

    public Point addPoint(PointDto pointDto, User user) {
        UserSkills skills = user.getUserSkills();
        boolean isHit = hitChecker.checkHit(pointDto);

        // REALITY GLITCH (luck)
        if (!isHit && skills.getRealityGlitchLevel() > 0) {
            double chance = skills.getRealityGlitchLevel() * 0.10;
            if (random.nextDouble() < chance) {
                isHit = true;
            }
        }

        // DATA MINE (XP boost)
        if (isHit) {
            double multiplier = 1.0 + (skills.getDataMineLevel() * 0.20);
            userService.grantHitReward(user.getUserStats(), multiplier);
        }

        Point point = new Point();
        point.setX(pointDto.getX());
        point.setY(pointDto.getY());
        point.setR(pointDto.getR());
        point.setHit(isHit);
        point.setUser(user);
        point.setRequestTime(LocalDateTime.now());
        pointStorage.addPoint(point);

        return point;
    }

    @Override
    public List<Point> getPoints(String username) {
        User user = userStorage.findByUsername(username);
        return pointStorage.getPoints(user.getUsername());
    }
}
