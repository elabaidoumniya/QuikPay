
package oi.hamadeni.quikpay.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.NoResultException;
import oi.hamadeni.quikpay.entity.Contrat;
import oi.hamadeni.quikpay.entity.Entreprise;
import oi.hamadeni.quikpay.enums.StatutContrat;

import java.util.List;

@Stateless
public class ContratDAO extends GenericDAOImpl<Contrat, Long> {

    public ContratDAO() {
        super(Contrat.class);
    }

    // ─── Trouver le contrat d'un employé (OneToOne) ──────────────
    public Contrat findByEmployeId(Long employeId) {
        try {
            return em.createQuery(
                            "SELECT c FROM Contrat c " +
                                    "WHERE c.employe.id = :employeId",
                            Contrat.class)
                    .setParameter("employeId", employeId)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    // ─── Récupérer le salaire net directement ────────────────────
    public Double getSalaireNetByEmployeId(Long employeId) {
        try {
            return em.createQuery(
                            "SELECT c.salaireNet FROM Contrat c " +
                                    "WHERE c.employe.id = :employeId",
                            Double.class)
                    .setParameter("employeId", employeId)
                    .getSingleResult();
        } catch (NoResultException e) {
            return 0.0;
        }
    }

    // ─── Vérifier si le contrat est ACTIF ────────────────────────
    public boolean isContratActif(Long employeId) {
        try {
            StatutContrat statut = em.createQuery(
                            "SELECT c.statut FROM Contrat c " +
                                    "WHERE c.employe.id = :employeId",
                            StatutContrat.class)
                    .setParameter("employeId", employeId)
                    .getSingleResult();
            return StatutContrat.ACTIF.equals(statut);
        } catch (NoResultException e) {
            return false;
        }
    }

    // ─── Nombre de contrats ACTIFS pour une entreprise ───────────
    public Long countActifsParEntreprise(Entreprise entreprise) {
        try {
            return em.createQuery(
                            "SELECT COUNT(c) FROM Contrat c " +
                                    "WHERE c.employe.entreprise = :entreprise " +
                                    "AND c.statut = :statut",
                            Long.class)
                    .setParameter("entreprise", entreprise)
                    .setParameter("statut", StatutContrat.ACTIF)
                    .getSingleResult();
        } catch (Exception e) {
            return 0L;
        }
    }

    // ─── Nombre de contrats SUSPENDUS pour une entreprise ────────
    public Long countSuspendusParEntreprise(Entreprise entreprise) {
        try {
            return em.createQuery(
                            "SELECT COUNT(c) FROM Contrat c " +
                                    "WHERE c.employe.entreprise = :entreprise " +
                                    "AND c.statut = :statut",
                            Long.class)
                    .setParameter("entreprise", entreprise)
                    .setParameter("statut", StatutContrat.SUSPENDU)
                    .getSingleResult();
        } catch (Exception e) {
            return 0L;
        }
    }

    // ─── Tous les contrats d'une entreprise ──────────────────────
    public List<Contrat> findParEntreprise(Entreprise entreprise) {
        return em.createQuery(
                        "SELECT c FROM Contrat c " +
                                "JOIN FETCH c.employe " +
                                "WHERE c.employe.entreprise = :entreprise " +
                                "ORDER BY c.dateDebut DESC",
                        Contrat.class)
                .setParameter("entreprise", entreprise)
                .getResultList();
    }
}