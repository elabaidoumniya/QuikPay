package oi.hamadeni.quikpay.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.NoResultException;
import oi.hamadeni.quikpay.entity.Employe;
import oi.hamadeni.quikpay.entity.RH;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.entity.Entreprise;
import oi.hamadeni.quikpay.enums.Role;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

@Stateless
public class UtilisateurDAO {

    @PersistenceContext
    private EntityManager em;

    public Utilisateur findByEmail(String email) {

        // 1. Chercher parmi les Employés
        try {
            return em.createQuery(
                            "SELECT e FROM Employe e " +
                                    "LEFT JOIN FETCH e.entreprise " +
                                    "WHERE e.email = :email",
                            Employe.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException ignored) {}

        // 2. Chercher parmi les RH
        try {
            return em.createQuery(
                            "SELECT r FROM RH r " +
                                    "LEFT JOIN FETCH r.entreprise " +
                                    "WHERE r.email = :email",
                            RH.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException ignored) {}

        try {
            Object[] row = (Object[]) em.createNativeQuery(
                            "SELECT id, email, password, nom, prenom " +
                                    "FROM utilisateurs " +
                                    "WHERE email = :email AND role = 'Admin'")
                    .setParameter("email", email)
                    .getSingleResult();

            RH admin = new RH();
            admin.setEmail((String) row[1]);
            admin.setPassword((String) row[2]);
            admin.setNom((String) row[3]);
            admin.setPrenom((String) row[4]);
            admin.setRole(Role.Admin);
            // Pas d'entreprise pour l'Admin — null volontaire
            return admin;

        } catch (NoResultException ignored) {}

        return null;
    }

    public Utilisateur findById(Long id) {
        try {
            return em.createQuery(
                            "SELECT e FROM Employe e LEFT JOIN FETCH e.entreprise WHERE e.id = :id",
                            Employe.class)
                    .setParameter("id", id)
                    .getSingleResult();
        } catch (NoResultException ignored) {}

        try {
            return em.createQuery(
                            "SELECT r FROM RH r LEFT JOIN FETCH r.entreprise WHERE r.id = :id",
                            RH.class)
                    .setParameter("id", id)
                    .getSingleResult();
        } catch (NoResultException ignored) {}

        return null;
    }

    public List<Utilisateur> findAll() {
        List<Utilisateur> result = new ArrayList<>();
        result.addAll(em.createQuery(
                "SELECT e FROM Employe e LEFT JOIN FETCH e.entreprise",
                Employe.class).getResultList());
        result.addAll(em.createQuery(
                "SELECT r FROM RH r LEFT JOIN FETCH r.entreprise",
                RH.class).getResultList());
        return result;
    }

    public List<Utilisateur> findByEntreprise(Entreprise entreprise) {
        List<Utilisateur> result = new ArrayList<>();
        result.addAll(em.createQuery(
                "SELECT e FROM Employe e WHERE e.entreprise = :ent",
                Employe.class).setParameter("ent", entreprise).getResultList());
        result.addAll(em.createQuery(
                "SELECT r FROM RH r WHERE r.entreprise = :ent",
                RH.class).setParameter("ent", entreprise).getResultList());
        return result;
    }

    public Utilisateur findByIdWithEntreprise(Long id) {
        return findById(id);
    }

    public void save(Utilisateur utilisateur) {
        if (utilisateur.getId() == null) {
            em.persist(utilisateur);
        } else {
            em.merge(utilisateur);
        }
    }

    public Utilisateur findRhByEntrepriseId(Long entrepriseId) {
        try {
            // D'abord chercher le RH actif
            return em.createQuery(
                            "SELECT u FROM Utilisateur u " +
                                    "WHERE u.entreprise.id = :eid " +
                                    "AND u.role = oi.hamadeni.quikpay.enums.Role.RH " +
                                    "AND u.actif = true",
                            Utilisateur.class)
                    .setParameter("eid", entrepriseId)
                    .setMaxResults(1)
                    .getSingleResult();
        } catch (NoResultException e) {
            // Sinon chercher le RH inactif (invitation en attente)
            try {
                return em.createQuery(
                                "SELECT u FROM Utilisateur u " +
                                        "WHERE u.entreprise.id = :eid " +
                                        "AND u.role = oi.hamadeni.quikpay.enums.Role.RH " +
                                        "ORDER BY u.id DESC",
                                Utilisateur.class)
                        .setParameter("eid", entrepriseId)
                        .setMaxResults(1)
                        .getSingleResult();
            } catch (NoResultException ex) {
                return null;
            }
        }
    }

    public void delete(Utilisateur utilisateur) {
        em.remove(em.contains(utilisateur) ? utilisateur : em.merge(utilisateur));
    }
    public Utilisateur update(Utilisateur u) {
        return em.merge(u);
    }
}
