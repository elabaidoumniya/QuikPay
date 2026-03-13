package oi.hamadeni.quikpay.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import oi.hamadeni.quikpay.entity.Entreprise;
import oi.hamadeni.quikpay.entity.RegleEntreprise;

import java.util.List;

@Stateless
public class RegleDAO {

    @PersistenceContext(unitName = "QuikPayPU")
    private EntityManager em;

    /**
     * Cherche la règle par l'ID de l'entreprise directement.
     * Pas de proxy Hibernate = pas de LazyInitializationException.
     */
    public RegleEntreprise findByEntrepriseId(Long entrepriseId) {
        List<RegleEntreprise> list = em.createQuery(
                        "SELECT r FROM RegleEntreprise r WHERE r.entreprise.id = :eid",
                        RegleEntreprise.class)
                .setParameter("eid", entrepriseId)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * Mise à jour d'une règle existante (déjà managée).
     */
    public void sauvegarder(RegleEntreprise regle) {
        if (regle.getId() == null) {
            em.persist(regle);
        } else {
            em.merge(regle);
        }
    }

    /**
     * Création d'une nouvelle règle en chargeant l'entreprise dans
     * la session JPA active (résout le "no session" sur le proxy).
     */
    public void sauvegarderAvecEntrepriseId(RegleEntreprise regle, Long entrepriseId) {
        // em.getReference() charge un proxy DANS la session JPA active
        Entreprise entreprise = em.getReference(Entreprise.class, entrepriseId);
        regle.setEntreprise(entreprise);
        em.persist(regle);
    }

    // Méthode legacy conservée pour compatibilité
    public RegleEntreprise findByEntreprise(Entreprise entreprise) {
        return findByEntrepriseId(entreprise.getId());
    }
}