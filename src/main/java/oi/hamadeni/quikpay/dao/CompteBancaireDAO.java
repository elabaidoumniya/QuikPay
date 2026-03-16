package oi.hamadeni.quikpay.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.NoResultException;
import oi.hamadeni.quikpay.entity.CompteBancaire;

import java.util.List;

@Stateless
public class CompteBancaireDAO extends GenericDAOImpl<CompteBancaire, Long> {

    public CompteBancaireDAO() {
        super(CompteBancaire.class);
    }

    // ─── OVERRIDE findAll avec SELECT explicite ───────────────────
    @Override
    public List<CompteBancaire> findAll() {
        return em.createQuery(
                        "SELECT c FROM CompteBancaire c " +
                                "JOIN FETCH c.employe " +
                                "ORDER BY c.dateCreation DESC",
                        CompteBancaire.class)
                .getResultList();
    }

    // ─── findById avec JOIN FETCH employe (évite LazyInitializationException) ──
    public CompteBancaire findByIdEager(Long id) {
        try {
            return em.createQuery(
                            "SELECT c FROM CompteBancaire c " +
                                    "JOIN FETCH c.employe " +
                                    "WHERE c.id = :id",
                            CompteBancaire.class)
                    .setParameter("id", id)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    // ─── Tous les comptes d'un employé ───────────────────────────
    public List<CompteBancaire> findByEmployeId(Long employeId) {
        return em.createQuery(
                        "SELECT c FROM CompteBancaire c " +
                                "WHERE c.employe.id = :employeId " +
                                "ORDER BY c.estPrincipal DESC, c.dateCreation DESC",
                        CompteBancaire.class)
                .setParameter("employeId", employeId)
                .getResultList();
    }

    // ─── Compte principal d'un employé ───────────────────────────
    public CompteBancaire findComptePrincipalByEmployeId(Long employeId) {
        try {
            return em.createQuery(
                            "SELECT c FROM CompteBancaire c " +
                                    "WHERE c.employe.id = :employeId " +
                                    "AND c.estPrincipal = true " +
                                    "AND c.estValide = true",
                            CompteBancaire.class)
                    .setParameter("employeId", employeId)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    // ─── Comptes valides d'un employé ────────────────────────────
    public List<CompteBancaire> findComptesValidsByEmployeId(Long employeId) {
        return em.createQuery(
                        "SELECT c FROM CompteBancaire c " +
                                "WHERE c.employe.id = :employeId " +
                                "AND c.estValide = true " +
                                "ORDER BY c.estPrincipal DESC",
                        CompteBancaire.class)
                .setParameter("employeId", employeId)
                .getResultList();
    }

    // ─── Trouver un compte par IBAN ──────────────────────────────
    public CompteBancaire findByIban(String iban) {
        try {
            return em.createQuery(
                            "SELECT c FROM CompteBancaire c " +
                                    "WHERE c.iban = :iban",
                            CompteBancaire.class)
                    .setParameter("iban", iban)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    // ─── Vérifier si un IBAN existe déjà ─────────────────────────
    public boolean existsByIban(String iban) {
        Long count = em.createQuery(
                        "SELECT COUNT(c) FROM CompteBancaire c " +
                                "WHERE c.iban = :iban",
                        Long.class)
                .setParameter("iban", iban)
                .getSingleResult();
        return count > 0;
    }

    // ─── Désactiver tous les comptes principaux d'un employé ─────
    public void resetComptePrincipal(Long employeId) {
        em.createQuery(
                        "UPDATE CompteBancaire c SET c.estPrincipal = false " +
                                "WHERE c.employe.id = :employeId")
                .setParameter("employeId", employeId)
                .executeUpdate();
    }

    // ─── Nombre de comptes valides d'un employé ──────────────────
    public Integer countComptesValidsByEmployeId(Long employeId) {
        Long count = em.createQuery(
                        "SELECT COUNT(c) FROM CompteBancaire c " +
                                "WHERE c.employe.id = :employeId " +
                                "AND c.estValide = true",
                        Long.class)
                .setParameter("employeId", employeId)
                .getSingleResult();
        return count != null ? count.intValue() : 0;
    }

    // ─── Nombre de comptes en attente (ni validés ni rejetés) ────
    public Long countEnAttente() {
        return em.createQuery(
                        "SELECT COUNT(c) FROM CompteBancaire c " +
                                "WHERE c.estValide = false AND c.estRejete = false",
                        Long.class)
                .getSingleResult();
    }
}