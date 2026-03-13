package oi.hamadeni.quikpay.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.NoResultException;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.entity.Entreprise;
import java.util.List;

@Stateless
public class UtilisateurDAO {

    @PersistenceContext
    private EntityManager em;

    public Utilisateur findByEmail(String email) {
        try {
            return em.createQuery("SELECT u FROM Utilisateur u WHERE u.email = :email", Utilisateur.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public Utilisateur findById(Long id) {
        return em.find(Utilisateur.class, id);
    }

    public List<Utilisateur> findAll() {
        return em.createQuery("SELECT u FROM Utilisateur u", Utilisateur.class).getResultList();
    }

    public List<Utilisateur> findByEntreprise(Entreprise entreprise) {
        return em.createQuery("SELECT u FROM Utilisateur u WHERE u.entreprise = :entreprise", Utilisateur.class)
                .setParameter("entreprise", entreprise)
                .getResultList();
    }

    public void save(Utilisateur utilisateur) {
        if (utilisateur.getId() == null) {
            em.persist(utilisateur);
        } else {
            em.merge(utilisateur);
        }
    }

    public void delete(Utilisateur utilisateur) {
        em.remove(em.contains(utilisateur) ? utilisateur : em.merge(utilisateur));
    }
    public Utilisateur findByIdWithEntreprise(Long id) {
        try {
            return em.createQuery(
                            "SELECT u FROM Utilisateur u LEFT JOIN FETCH u.entreprise WHERE u.id = :id",
                            Utilisateur.class)
                    .setParameter("id", id)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}