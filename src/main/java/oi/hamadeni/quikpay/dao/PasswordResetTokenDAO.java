package oi.hamadeni.quikpay.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import oi.hamadeni.quikpay.entity.PasswordResetToken;

import java.time.LocalDateTime;
import java.util.List;

@Stateless
public class PasswordResetTokenDAO {

    @PersistenceContext(unitName = "QuikPayPU")
    private EntityManager em;


    public PasswordResetToken save(PasswordResetToken token) {
        em.persist(token);
        em.flush();
        return token;
    }


    public PasswordResetToken findByToken(String tokenValue) {
        try {
            return em.createQuery(
                            "SELECT t FROM PasswordResetToken t " +
                                    "JOIN FETCH t.utilisateur " +
                                    "WHERE t.token = :token",
                            PasswordResetToken.class)
                    .setParameter("token", tokenValue)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public List<PasswordResetToken> findActiveByUtilisateurId(Long utilisateurId) {
        return em.createQuery(
                        "SELECT t FROM PasswordResetToken t " +
                                "WHERE t.utilisateur.id = :uid " +
                                "AND t.utilise = false " +
                                "AND t.expiresAt > :now",
                        PasswordResetToken.class)
                .setParameter("uid", utilisateurId)
                .setParameter("now", LocalDateTime.now())
                .getResultList();
    }


    public PasswordResetToken update(PasswordResetToken token) {
        return em.merge(token);
    }

    public int invalidateAllForUser(Long utilisateurId) {
        return em.createQuery(
                        "UPDATE PasswordResetToken t " +
                                "SET t.utilise = true " +
                                "WHERE t.utilisateur.id = :uid AND t.utilise = false")
                .setParameter("uid", utilisateurId)
                .executeUpdate();
    }

    public int deleteExpired() {
        return em.createQuery(
                        "DELETE FROM PasswordResetToken t " +
                                "WHERE t.expiresAt < :limit")
                .setParameter("limit", LocalDateTime.now().minusHours(24))
                .executeUpdate();
    }
}