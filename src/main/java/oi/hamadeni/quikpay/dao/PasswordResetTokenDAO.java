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

    // Version ultra-simplifiée - sans JOIN, sans FETCH
    public PasswordResetToken findByToken(String tokenValue) {
        try {
            return em.createQuery(
                            "SELECT t FROM PasswordResetToken t WHERE t.token = :token",
                            PasswordResetToken.class)
                    .setParameter("token", tokenValue)
                    .getSingleResult();
        } catch (NoResultException e) {
            System.out.println("Token non trouvé: " + tokenValue);
            return null;
        } catch (Exception e) {
            System.out.println("Erreur findByToken: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public PasswordResetToken update(PasswordResetToken token) {
        return em.merge(token);
    }

    public void invalidateAllForUser(Long utilisateurId) {
        em.createQuery(
                        "UPDATE PasswordResetToken t SET t.utilise = true " +
                                "WHERE t.utilisateur.id = :userId AND t.utilise = false")
                .setParameter("userId", utilisateurId)
                .executeUpdate();
    }
}