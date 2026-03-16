package oi.hamadeni.quikpay.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.*;
import oi.hamadeni.quikpay.entity.Employe;
import java.util.List;
import oi.hamadeni.quikpay.entity.Entreprise;
import java.util.ArrayList;
@Stateless
public class EmployeDAO {

    @PersistenceContext(unitName = "QuikPayPU")
    private EntityManager em;

    public List<Employe> findAll() {
        return em.createQuery("SELECT e FROM Employe e", Employe.class)
                .getResultList();
    }

    public Employe findById(Long id) {
        return em.find(Employe.class, id);
    }

    public void save(Employe e) {
        em.persist(e);
    }

    public Employe update(Employe e) {
        return em.merge(e);
    }

    public void delete(Long id) {
        Employe e = em.find(Employe.class, id);
        if (e != null) em.remove(e);
    }


    public List<Object[]> statistiquesAdoptionParMois(Entreprise entreprise, int nbMois) {
        try {
            // Cette requête est complexe, à adapter selon votre modèle
            return em.createQuery("SELECT FUNCTION('DATE_FORMAT', e.dateEmbauche, '%Y-%m'), COUNT(e) FROM Employe e WHERE e.entreprise = :entreprise GROUP BY FUNCTION('DATE_FORMAT', e.dateEmbauche, '%Y-%m') ORDER BY FUNCTION('DATE_FORMAT', e.dateEmbauche, '%Y-%m') DESC", Object[].class)
                    .setParameter("entreprise", entreprise)
                    .setMaxResults(nbMois)
                    .getResultList();
        } catch (Exception e) {
            return List.of();
        }
    }
    // Dans EmployeDAO.java, ajoutez ces méthodes
    public Long countActifsParEntreprise(Entreprise entreprise) {
        try {
            return em.createQuery("SELECT COUNT(e) FROM Employe e WHERE e.entreprise = :entreprise AND e.contrat.statut = 'ACTIF'", Long.class)
                    .setParameter("entreprise", entreprise)
                    .getSingleResult();
        } catch (Exception e) {
            return 0L;
        }
    }

    public List<Employe> findDerniersParEntreprise(Entreprise entreprise, int limit) {
        try {
            return em.createQuery("SELECT e FROM Employe e WHERE e.entreprise = :entreprise ORDER BY e.dateEmbauche DESC", Employe.class)
                    .setParameter("entreprise", entreprise)
                    .setMaxResults(limit)
                    .getResultList();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
    // ─── Trouver par email ────────────────────────────────────────
    public Employe findByEmail(String email) {
        try {
            return em.createQuery(
                            "SELECT e FROM Employe e " +
                                    "WHERE e.email = :email",
                            Employe.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}