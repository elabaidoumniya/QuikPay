package oi.hamadeni.quikpay.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import oi.hamadeni.quikpay.entity.RhInvitationToken;

@Stateless
public class RhInvitationTokenDAO {

    @PersistenceContext(unitName = "QuikPayPU")
    private EntityManager em;

    public RhInvitationToken save(RhInvitationToken token) {
        em.persist(token);
        em.flush();
        return token;
    }

    // Version CORRECTE - sans alias pour les FETCH JOIN
    public RhInvitationToken findByToken(String tokenValue) {
        try {
            return em.createQuery(
                            "SELECT t FROM RhInvitationToken t " +
                                    "JOIN FETCH t.utilisateur " +
                                    "LEFT JOIN FETCH t.utilisateur.entreprise " +
                                    "WHERE t.token = :token",
                            RhInvitationToken.class)
                    .setParameter("token", tokenValue)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public RhInvitationToken update(RhInvitationToken token) {
        return em.merge(token);
    }

    public int invalidateAllForUser(Long utilisateurId) {
        return em.createQuery(
                        "UPDATE RhInvitationToken t " +
                                "SET t.utilise = true " +
                                "WHERE t.utilisateur.id = :uid AND t.utilise = false")
                .setParameter("uid", utilisateurId)
                .executeUpdate();
    }
}