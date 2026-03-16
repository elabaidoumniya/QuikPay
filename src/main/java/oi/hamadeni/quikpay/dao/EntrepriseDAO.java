package oi.hamadeni.quikpay.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import oi.hamadeni.quikpay.entity.Entreprise;

import java.util.List;

@Stateless
public class EntrepriseDAO {

    @PersistenceContext(unitName = "QuikPayPU")
    private EntityManager em;

    public List<Entreprise> findAll() {
        return em.createQuery("SELECT e FROM Entreprise e ORDER BY e.nom ASC", Entreprise.class)
                .getResultList();
    }

    public Entreprise findById(Long id) {
        return em.find(Entreprise.class, id);
    }

    public void save(Entreprise e) {
        em.persist(e);
    }

    public Entreprise update(Entreprise e) {
        return em.merge(e);
    }

    public void delete(Long id) {
        Entreprise e = em.find(Entreprise.class, id);
        if (e != null) em.remove(e);
    }

    public long countAll() {
        return em.createQuery("SELECT COUNT(e) FROM Entreprise e", Long.class)
                .getSingleResult();
    }

    // ─── Fix : utiliser la table employes directement ─────────────
    // TYPE(u) cause un NullPointerException avec Hibernate 6 + table-per-class
    // On passe par la table employes via une jointure native sur l'entité Employe
    public long countEmployes() {
        try {
            return em.createQuery(
                    "SELECT COUNT(emp) FROM Employe emp",
                    Long.class
            ).getSingleResult();
        } catch (Exception ex) {
            ex.printStackTrace();
            return 0L;
        }
    }

    /** Compte les utilisateurs d'une entreprise SANS charger la collection lazy. */
    public long countUtilisateursByEntrepriseId(Long entrepriseId) {
        try {
            return em.createQuery(
                            "SELECT COUNT(u) FROM Utilisateur u WHERE u.entreprise.id = :eid",
                            Long.class)
                    .setParameter("eid", entrepriseId)
                    .getSingleResult();
        } catch (Exception e) {
            return 0L;
        }
    }

    public boolean existsBySiret(String siret, Long excludeId) {
        String jpql = excludeId == null
                ? "SELECT COUNT(e) FROM Entreprise e WHERE e.siret = :siret"
                : "SELECT COUNT(e) FROM Entreprise e WHERE e.siret = :siret AND e.id <> :id";
        var q = em.createQuery(jpql, Long.class).setParameter("siret", siret);
        if (excludeId != null) q.setParameter("id", excludeId);
        return q.getSingleResult() > 0;
    }

    public boolean existsByEmail(String email, Long excludeId) {
        String jpql = excludeId == null
                ? "SELECT COUNT(e) FROM Entreprise e WHERE e.email = :email"
                : "SELECT COUNT(e) FROM Entreprise e WHERE e.email = :email AND e.id <> :id";
        var q = em.createQuery(jpql, Long.class).setParameter("email", email);
        if (excludeId != null) q.setParameter("id", excludeId);
        return q.getSingleResult() > 0;
    }
}