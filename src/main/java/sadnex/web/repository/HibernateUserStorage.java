package sadnex.web.repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import sadnex.web.entity.User;

@Stateless
public class HibernateUserStorage implements UserStorage {
    @PersistenceContext(unitName = "web-lab4")
    private EntityManager em;

    @Override
    public User findByUsername(String username) {
        try {
            return em.createQuery(
                            "SELECT u FROM User u " +
                                    "LEFT JOIN FETCH u.userStats " +
                                    "LEFT JOIN FETCH u.userSkills " +
                                    "WHERE u.username = :username", User.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public boolean exists(String username) {
        Long count = em.createQuery(
                        "SELECT COUNT(u) FROM User u " +
                                "WHERE u.username = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult();
        return count > 0;
    }

    @Override
    @Transactional
    public void addUser(User user) {
        em.persist(user);
    }

    @Override
    public void removeUser(User user) {
        em.remove(user);
    }

    @Override
    public void close() {
        // Fun fact: Wildfly manages transactions automatically via JTA
    }
}
