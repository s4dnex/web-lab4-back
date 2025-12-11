package sadnex.web.repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import sadnex.web.entity.Point;

import java.util.List;

@Stateless
public class HibernatePointStorage implements PointStorage {
    @PersistenceContext(unitName = "web-lab4")
    private EntityManager entityManager;

    @Override
    @Transactional
    public void addPoint(Point point) {
        entityManager.persist(point);
    }

    @Override
    public List<Point> getPoints(String username) {
        // TODO
        return entityManager
                .createQuery("SELECT p FROM Point AS p ORDER BY p.requestTime DESC", Point.class)
                .getResultList();
    }

    @Override
    public void close() {
        // Fun fact: Wildfly manages transactions automatically via JTA
    }
}
