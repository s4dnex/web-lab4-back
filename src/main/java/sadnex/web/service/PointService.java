package sadnex.web.service;

import sadnex.web.dto.PointDto;
import sadnex.web.entity.Point;

import java.util.List;

public interface PointService {
    public List<Point> getPoints(String username);

    public Point addPoint(PointDto point, String username);
}
