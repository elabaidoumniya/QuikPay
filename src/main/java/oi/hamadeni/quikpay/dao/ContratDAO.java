package oi.hamadeni.quikpay.dao;


import jakarta.ejb.Stateless;
import jakarta.persistence.NoResultException;
import oi.hamadeni.quikpay.entity.Contrat;
import oi.hamadeni.quikpay.enums.StatutContrat;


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
}
