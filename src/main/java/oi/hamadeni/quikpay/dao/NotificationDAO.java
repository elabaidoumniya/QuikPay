package oi.hamadeni.quikpay.dao;


import oi.hamadeni.quikpay.entity.Notification;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@Stateless
public class NotificationDAO {

    @PersistenceContext
    private EntityManager em;

    // ─── Save ─────────────────────────────────────────────────────────────────

    public void save(Notification notification) {
        em.persist(notification);
    }

    // ─── Update ───────────────────────────────────────────────────────────────

    public void update(Notification notification) {
        em.merge(notification);
    }

    // ─── Find ─────────────────────────────────────────────────────────────────

    public Notification findById(Long id) {
        return em.find(Notification.class, id);
    }

    public List<Notification> findByUserId(String userId) {
        return em.createQuery(
                        "SELECT n FROM Notification n " +
                                "WHERE n.userId = :userId " +
                                "ORDER BY n.createdAt DESC",
                        Notification.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public List<Notification> findUnread(String userId) {
        return em.createQuery(
                        "SELECT n FROM Notification n " +
                                "WHERE n.userId = :userId " +
                                "AND n.lu = false " +
                                "ORDER BY n.createdAt DESC",
                        Notification.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public long countUnread(String userId) {
        return em.createQuery(
                        "SELECT COUNT(n) FROM Notification n " +
                                "WHERE n.userId = :userId " +
                                "AND n.lu = false",
                        Long.class)
                .setParameter("userId", userId)
                .getSingleResult();
    }

    // ─── Delete ───────────────────────────────────────────────────────────────

    public void delete(Long id) {
        Notification notification = findById(id);
        if (notification != null) {
            em.remove(notification);
        }
    }

    public void deleteAllByUserId(String userId) {
        em.createQuery(
                        "DELETE FROM Notification n " +
                                "WHERE n.userId = :userId")
                .setParameter("userId", userId)
                .executeUpdate();
    }
}
