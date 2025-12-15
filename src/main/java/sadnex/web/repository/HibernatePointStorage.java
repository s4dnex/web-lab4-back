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
    private EntityManager em;

    @Override
    @Transactional
    public void addPoint(Point point) {
        em.persist(point);
    }

    @Override
    public List<Point> getPoints(String username) {
        return em.createQuery(
                "SELECT p FROM Point AS p " +
                        "WHERE p.user.username = :username " +
                        "ORDER BY p.requestTime DESC", Point.class)
                .setParameter("username", username)
                .getResultList();
    }

    @Override
    public void close() {
        // Fun fact: Wildfly manages transactions automatically via JTA
    }
}
