package sadnex.web.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import sadnex.web.dto.PointDto;
import sadnex.web.entity.Point;
import sadnex.web.entity.User;
import sadnex.web.repository.PointStorage;
import sadnex.web.repository.UserStorage;
import sadnex.web.util.HitChecker;

import java.time.LocalDateTime;
import java.util.List;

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


    @Override
    public Point addPoint(PointDto pointDto, String username) {
        User user = userStorage.findByUsername(username);

        Point point = new Point();
        point.setX(pointDto.getX());
        point.setY(pointDto.getY());
        point.setR(pointDto.getR());
        point.setRequestTime(LocalDateTime.now());
        point.setUser(user);
        point.setHit(hitChecker.checkHit(pointDto));

        if (point.isHit()) {
            userService.grantHitReward(user.getUserStats());
        }

        pointStorage.addPoint(point);
        return point;
    }

    @Override
    public List<Point> getPoints(String username) {
        User user = userStorage.findByUsername(username);
        return pointStorage.getPoints(user.getUsername());
    }
}
