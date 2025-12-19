package sadnex.web.service;

import sadnex.web.dto.PointDto;
import sadnex.web.entity.Point;

import java.util.List;

public interface PointService {
    public List<Point> getPoints(String username);

    public List<Point> processPointRequest(PointDto point, String username);
}
