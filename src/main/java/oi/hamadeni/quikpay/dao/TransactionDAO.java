package oi.hamadeni.quikpay.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.NoResultException;
import oi.hamadeni.quikpay.entity.Transaction;
import oi.hamadeni.quikpay.enums.StatutTransaction;

import java.time.LocalDateTime;
import java.util.List;

@Stateless
public class TransactionDAO extends GenericDAOImpl<Transaction, Long> {

    public TransactionDAO() {
        super(Transaction.class);
    }

    // ─── Toutes les transactions d'un compte bancaire ────────────
    public List<Transaction> findByCompteId(Long compteId) {
        return em.createQuery(
                        "SELECT t FROM Transaction t " +
                                "WHERE t.compteBancaire.id = :compteId " +
                                "ORDER BY t.dateDemande DESC",
                        Transaction.class)
                .setParameter("compteId", compteId)
                .getResultList();
    }

    // ─── Transactions du mois en cours pour un compte ────────────
    public List<Transaction> findByCompteIdAndMoisCourant(Long compteId) {
        LocalDateTime debutMois  = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime maintenant = LocalDateTime.now();
        return em.createQuery(
                        "SELECT t FROM Transaction t " +
                                "WHERE t.compteBancaire.id = :compteId " +
                                "AND t.dateDemande BETWEEN :debut AND :fin " +
                                "ORDER BY t.dateDemande DESC",
                        Transaction.class)
                .setParameter("compteId", compteId)
                .setParameter("debut", debutMois)
                .setParameter("fin", maintenant)
                .getResultList();
    }

    // ─── Total retiré ce mois pour un compte (VALIDEE + TRANSFERE)
    public Double getTotalRetraitMoisCourant(Long compteId) {
        LocalDateTime debutMois  = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime maintenant = LocalDateTime.now();
        try {
            Double total = em.createQuery(
                            "SELECT SUM(t.montant) FROM Transaction t " +
                                    "WHERE t.compteBancaire.id = :compteId " +
                                    "AND t.statut IN (:statut1, :statut2) " +
                                    "AND t.dateDemande BETWEEN :debut AND :fin",
                            Double.class)
                    .setParameter("compteId", compteId)
                    .setParameter("statut1", StatutTransaction.VALIDEE)
                    .setParameter("statut2", StatutTransaction.TRANSFERE)
                    .setParameter("debut", debutMois)
                    .setParameter("fin", maintenant)
                    .getSingleResult();
            return total != null ? total : 0.0;
        } catch (NoResultException e) { return 0.0; }
    }

    // ─── Nombre de retraits ce mois pour un compte ───────────────
    public Integer getNbRetraitsMoisCourant(Long compteId) {
        LocalDateTime debutMois  = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime maintenant = LocalDateTime.now();
        Long count = em.createQuery(
                        "SELECT COUNT(t) FROM Transaction t " +
                                "WHERE t.compteBancaire.id = :compteId " +
                                "AND t.statut IN (:statut1, :statut2) " +
                                "AND t.dateDemande BETWEEN :debut AND :fin",
                        Long.class)
                .setParameter("compteId", compteId)
                .setParameter("statut1", StatutTransaction.VALIDEE)
                .setParameter("statut2", StatutTransaction.TRANSFERE)
                .setParameter("debut", debutMois)
                .setParameter("fin", maintenant)
                .getSingleResult();
        return count != null ? count.intValue() : 0;
    }

    // ─── Nombre de retraits par mois/année (pour stats RH) ───────
    public Long getNbRetraitsByMois(int mois, int annee) {
        LocalDateTime debut = LocalDateTime.of(annee, mois, 1, 0, 0, 0);
        LocalDateTime fin   = debut.plusMonths(1).minusSeconds(1);
        return em.createQuery(
                        "SELECT COUNT(t) FROM Transaction t " +
                                "WHERE t.dateDemande BETWEEN :debut AND :fin",
                        Long.class)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getSingleResult();
    }

    // ─── Dernières N transactions d'un compte ────────────────────
    public List<Transaction> findDernieresByCompteId(Long compteId, int limit) {
        return em.createQuery(
                        "SELECT t FROM Transaction t " +
                                "WHERE t.compteBancaire.id = :compteId " +
                                "ORDER BY t.dateDemande DESC",
                        Transaction.class)
                .setParameter("compteId", compteId)
                .setMaxResults(limit)
                .getResultList();
    }

    // ─── Transactions par statut pour un compte ──────────────────
    public List<Transaction> findByCompteIdAndStatut(Long compteId, StatutTransaction statut) {
        return em.createQuery(
                        "SELECT t FROM Transaction t " +
                                "WHERE t.compteBancaire.id = :compteId " +
                                "AND t.statut = :statut " +
                                "ORDER BY t.dateDemande DESC",
                        Transaction.class)
                .setParameter("compteId", compteId)
                .setParameter("statut", statut)
                .getResultList();
    }

    // ─── Toutes les transactions d'un employé (tous ses comptes) ─
    public List<Transaction> findAllByEmployeId(Long employeId) {
        return em.createQuery(
                        "SELECT t FROM Transaction t " +
                                "WHERE t.compteBancaire.employe.id = :employeId " +
                                "ORDER BY t.dateDemande DESC",
                        Transaction.class)
                .setParameter("employeId", employeId)
                .getResultList();
    }

    // ─── Filtrer par statut pour un employé ──────────────────────
    public List<Transaction> findByEmployeIdAndStatut(Long employeId, StatutTransaction statut) {
        return em.createQuery(
                        "SELECT t FROM Transaction t " +
                                "WHERE t.compteBancaire.employe.id = :employeId " +
                                "AND t.statut = :statut " +
                                "ORDER BY t.dateDemande DESC",
                        Transaction.class)
                .setParameter("employeId", employeId)
                .setParameter("statut", statut)
                .getResultList();
    }

    // ─── Filtrer par mois/année pour un employé ──────────────────
    public List<Transaction> findByEmployeIdAndMois(Long employeId, int mois, int annee) {
        LocalDateTime debut = LocalDateTime.of(annee, mois, 1, 0, 0, 0);
        LocalDateTime fin   = debut.plusMonths(1).minusSeconds(1);
        return em.createQuery(
                        "SELECT t FROM Transaction t " +
                                "WHERE t.compteBancaire.employe.id = :employeId " +
                                "AND t.dateDemande BETWEEN :debut AND :fin " +
                                "ORDER BY t.dateDemande DESC",
                        Transaction.class)
                .setParameter("employeId", employeId)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getResultList();
    }

    // ─── Filtrer par mois + statut pour un employé ───────────────
    public List<Transaction> findByEmployeIdAndMoisAndStatut(Long employeId, int mois, int annee, StatutTransaction statut) {
        LocalDateTime debut = LocalDateTime.of(annee, mois, 1, 0, 0, 0);
        LocalDateTime fin   = debut.plusMonths(1).minusSeconds(1);
        return em.createQuery(
                        "SELECT t FROM Transaction t " +
                                "WHERE t.compteBancaire.employe.id = :employeId " +
                                "AND t.statut = :statut " +
                                "AND t.dateDemande BETWEEN :debut AND :fin " +
                                "ORDER BY t.dateDemande DESC",
                        Transaction.class)
                .setParameter("employeId", employeId)
                .setParameter("statut", statut)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getResultList();
    }

    // ─── Total retraits par mois pour un employé ─────────────────
    public Double getTotalRetraitsByEmployeIdAndMois(Long employeId, int mois, int annee) {
        LocalDateTime debut = LocalDateTime.of(annee, mois, 1, 0, 0, 0);
        LocalDateTime fin   = debut.plusMonths(1).minusSeconds(1);
        try {
            Double total = em.createQuery(
                            "SELECT SUM(t.montant) FROM Transaction t " +
                                    "WHERE t.compteBancaire.employe.id = :employeId " +
                                    "AND t.statut IN (:s1, :s2) " +
                                    "AND t.dateDemande BETWEEN :debut AND :fin",
                            Double.class)
                    .setParameter("employeId", employeId)
                    .setParameter("s1", StatutTransaction.VALIDEE)
                    .setParameter("s2", StatutTransaction.TRANSFERE)
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .getSingleResult();
            return total != null ? total : 0.0;
        } catch (NoResultException e) { return 0.0; }
    }

    // ─── Nb retraits en attente par mois pour un employé ─────────
    public Long getNbEnAttenteByEmployeIdAndMois(Long employeId, int mois, int annee) {
        LocalDateTime debut = LocalDateTime.of(annee, mois, 1, 0, 0, 0);
        LocalDateTime fin   = debut.plusMonths(1).minusSeconds(1);
        return em.createQuery(
                        "SELECT COUNT(t) FROM Transaction t " +
                                "WHERE t.compteBancaire.employe.id = :employeId " +
                                "AND t.statut = :statut " +
                                "AND t.dateDemande BETWEEN :debut AND :fin",
                        Long.class)
                .setParameter("employeId", employeId)
                .setParameter("statut", StatutTransaction.EN_ATTENTE)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getSingleResult();
    }

    // ─── Toutes les transactions EN_ATTENTE (pour RH) ────────────
    public List<Transaction> findAllEnAttente() {
        return em.createQuery(
                        "SELECT t FROM Transaction t " +
                                "WHERE t.statut = :statut " +
                                "ORDER BY t.dateDemande ASC",
                        Transaction.class)
                .setParameter("statut", StatutTransaction.EN_ATTENTE)
                .getResultList();
    }

    // ─── Transactions EN_ATTENTE par entreprise (pour RH) ────────
    public List<Transaction> findEnAttenteByEntrepriseId(Long entrepriseId) {
        return em.createQuery(
                        "SELECT t FROM Transaction t " +
                                "WHERE t.statut = :statut " +
                                "AND t.compteBancaire.employe.entreprise.id = :entrepriseId " +
                                "ORDER BY t.dateDemande ASC",
                        Transaction.class)
                .setParameter("statut", StatutTransaction.EN_ATTENTE)
                .setParameter("entrepriseId", entrepriseId)
                .getResultList();
    }

    // ═══════════════════════════════════════════════════════════════
    // MÉTHODES DASHBOARD ADMIN
    // ═══════════════════════════════════════════════════════════════

    // ─── Volume total retiré (toutes transactions VALIDEES) ───────
    public Double volumeTotal() {
        try {
            Double result = em.createQuery(
                            "SELECT SUM(t.montant) FROM Transaction t " +
                                    "WHERE t.statut = :statut",
                            Double.class)
                    .setParameter("statut", StatutTransaction.VALIDEE)
                    .getSingleResult();
            return result != null ? result : 0.0;
        } catch (Exception e) { return 0.0; }
    }

    // ─── Volume ce mois (VALIDEE) ─────────────────────────────────
    public Double volumeMoisCourant() {
        try {
            LocalDateTime debut = LocalDateTime.now()
                    .withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
            Double result = em.createQuery(
                            "SELECT SUM(t.montant) FROM Transaction t " +
                                    "WHERE t.statut = :statut AND t.dateDemande >= :debut",
                            Double.class)
                    .setParameter("statut", StatutTransaction.VALIDEE)
                    .setParameter("debut", debut)
                    .getSingleResult();
            return result != null ? result : 0.0;
        } catch (Exception e) { return 0.0; }
    }

    // ─── Nombre de transactions ce mois (tous statuts) ───────────
    public Long countMoisCourant() {
        try {
            LocalDateTime debut = LocalDateTime.now()
                    .withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
            return em.createQuery(
                            "SELECT COUNT(t) FROM Transaction t " +
                                    "WHERE t.dateDemande >= :debut",
                            Long.class)
                    .setParameter("debut", debut)
                    .getSingleResult();
        } catch (Exception e) { return 0L; }
    }

    // ─── Taux de succès : VALIDEE / total * 100 ──────────────────
    public Double tauxSucces() {
        try {
            Long total = em.createQuery(
                            "SELECT COUNT(t) FROM Transaction t", Long.class)
                    .getSingleResult();
            if (total == 0) return 0.0;
            Long validees = em.createQuery(
                            "SELECT COUNT(t) FROM Transaction t WHERE t.statut = :s",
                            Long.class)
                    .setParameter("s", StatutTransaction.VALIDEE)
                    .getSingleResult();
            return (validees * 100.0) / total;
        } catch (Exception e) { return 0.0; }
    }

    // ─── Top 5 entreprises par volume de retraits ─────────────────
    public List<Object[]> topEntreprises() {
        try {
            return em.createQuery(
                            "SELECT e.nom, SUM(t.montant), COUNT(t) " +
                                    "FROM Transaction t " +
                                    "JOIN t.compteBancaire cb " +
                                    "JOIN cb.employe emp " +
                                    "JOIN emp.entreprise e " +
                                    "WHERE t.statut = :statut " +
                                    "GROUP BY e.id, e.nom " +
                                    "ORDER BY SUM(t.montant) DESC",
                            Object[].class)
                    .setParameter("statut", StatutTransaction.VALIDEE)
                    .setMaxResults(5)
                    .getResultList();
        } catch (Exception e) { return List.of(); }
    }
}