package oi.hamadeni.quikpay.service;


import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import oi.hamadeni.quikpay.dao.CompteBancaireDAO;
import oi.hamadeni.quikpay.dao.ContratDAO;
import oi.hamadeni.quikpay.dao.RegleDAO;
import oi.hamadeni.quikpay.dao.TransactionDAO;
import oi.hamadeni.quikpay.entity.CompteBancaire;
import oi.hamadeni.quikpay.entity.Contrat;
import oi.hamadeni.quikpay.entity.Employe;
import oi.hamadeni.quikpay.entity.RegleEntreprise;

import java.time.LocalDate;
import java.time.YearMonth;

@Stateless
public class SalaireService {

    @Inject
    private ContratDAO contratDAO;

    @Inject
    private TransactionDAO transactionDAO;

    @Inject
    private CompteBancaireDAO compteBancaireDAO;

    @Inject
    private RegleDAO regleDAO;

    // ────────────────────────────────────────────────────────────
    // 1. SALAIRE NET
    // → directement depuis le contrat (déjà net dans la BD)
    // ────────────────────────────────────────────────────────────
    public Double getSalaireNet(Employe employe) {
        Contrat contrat = contratDAO.findByEmployeId(employe.getId());
        if (contrat == null) return 0.0;
        return contrat.getSalaireNet();
    }

    // ────────────────────────────────────────────────────────────
    // 2. SALAIRE GAGNÉ
    // → salaire net proratisé selon les jours travaillés ce mois
    //
    //   formule :
    //   salaireGagné = (salaireNet / nbJoursMois) × joursTravailleurs
    //
    //   joursTravailleurs = aujourd'hui - 1er du mois + 1
    //   MAIS si on dépasse le jour de clôture → on plafonne
    // ────────────────────────────────────────────────────────────
    public Double getSalaireGagne(Employe employe) {
        Double salaireNet = getSalaireNet(employe);
        if (salaireNet == 0.0) return 0.0;

        RegleEntreprise regle = getRegle(employe);

        LocalDate aujourd_hui  = LocalDate.now();
        YearMonth moisCourant  = YearMonth.of(aujourd_hui.getYear(), aujourd_hui.getMonth());
        int nbJoursMois        = moisCourant.lengthOfMonth();

        // Si jour de clôture défini → on plafonne les jours travaillés
        int jourCloture = (regle != null && regle.getJourClotureMensuelle() != null)
                ? regle.getJourClotureMensuelle()
                : nbJoursMois;

        int jourActuel         = Math.min(aujourd_hui.getDayOfMonth(), jourCloture);
        int jourDebut          = 1;
        int joursTravailleurs  = jourActuel - jourDebut + 1;

        return arrondir((salaireNet / nbJoursMois) * joursTravailleurs);
    }

    // ────────────────────────────────────────────────────────────
    // 3. SALAIRE RETIRABLE
    // → ce que l'employé peut encore retirer ce mois
    //
    //   formule :
    //   plafondAutorisé  = MIN(
    //       salaireGagné × (pourcentageMax / 100),
    //       plafondMontantRetrait
    //   )
    //   salaireRetirable = plafondAutorisé - totalDéjàRetiréCeMois
    // ────────────────────────────────────────────────────────────
    public Double getSalaireRetirable(Employe employe) {
        Double salaireGagne = getSalaireGagne(employe);
        if (salaireGagne == 0.0) return 0.0;

        RegleEntreprise regle = getRegle(employe);
        if (regle == null) return 0.0;

        // ── Pourcentage max autorisé ──────────────────────────────
        double pourcentageMax   = regle.getPourcentageSalaireMax() != null
                ? regle.getPourcentageSalaireMax() : 100.0;

        // ── Plafond par retrait ───────────────────────────────────
        double plafondRetrait   = regle.getPlafondMontantRetrait() != null
                ? regle.getPlafondMontantRetrait() : Double.MAX_VALUE;

        // ── Calcul du plafond autorisé ce mois ───────────────────
        double plafondAutorise  = Math.min(
                salaireGagne * (pourcentageMax / 100.0),
                plafondRetrait
        );

        // ── Total déjà retiré ce mois (VALIDEE uniquement) ───────
        CompteBancaire comptePrincipal = compteBancaireDAO
                .findComptePrincipalByEmployeId(employe.getId());

        double dejaRetire = 0.0;
        if (comptePrincipal != null) {
            dejaRetire = transactionDAO
                    .getTotalRetraitMoisCourant(comptePrincipal.getId());
        }

        // ── Montant retirable restant ─────────────────────────────
        double retirable = plafondAutorise - dejaRetire;
        return arrondir(Math.max(retirable, 0.0));   // jamais négatif
    }

    // ────────────────────────────────────────────────────────────
    // 4. NB RETRAITS RESTANTS CE MOIS
    // ────────────────────────────────────────────────────────────
    public Integer getNbRetraitsRestants(Employe employe) {
        RegleEntreprise regle = getRegle(employe);
        if (regle == null || regle.getNbRetraitMaxMois() == null) return 0;

        CompteBancaire comptePrincipal = compteBancaireDAO
                .findComptePrincipalByEmployeId(employe.getId());
        if (comptePrincipal == null) return 0;

        int dejaEffectues = transactionDAO
                .getNbRetraitsMoisCourant(comptePrincipal.getId());

        int restants = regle.getNbRetraitMaxMois() - dejaEffectues;
        return Math.max(restants, 0);   // jamais négatif
    }

    // ────────────────────────────────────────────────────────────
    // 5. VÉRIFIER SI UN RETRAIT EST AUTORISÉ
    // ────────────────────────────────────────────────────────────
    public boolean isRetraitAutorise(Employe employe, Double montantDemande) {

        // ── Règle 1 : contrat actif ───────────────────────────────
        if (!contratDAO.isContratActif(employe.getId()))
            return false;

        // ── Règle 2 : nb retraits restants > 0 ───────────────────
        if (getNbRetraitsRestants(employe) <= 0)
            return false;

        // ── Règle 3 : montant ≤ salaire retirable ────────────────
        if (montantDemande > getSalaireRetirable(employe))
            return false;

        // ── Règle 4 : montant ≤ plafond par retrait ──────────────
        RegleEntreprise regle = getRegle(employe);
        if (regle != null && regle.getPlafondMontantRetrait() != null) {
            if (montantDemande > regle.getPlafondMontantRetrait())
                return false;
        }

        // ── Règle 5 : on n'est pas après le jour de clôture ──────
        if (regle != null && regle.getJourClotureMensuelle() != null) {
            int jourAujourdhui = LocalDate.now().getDayOfMonth();
            if (jourAujourdhui > regle.getJourClotureMensuelle())
                return false;
        }

        return true;
    }

    // ────────────────────────────────────────────────────────────
    // HELPERS PRIVÉS
    // ────────────────────────────────────────────────────────────

    // Récupère la règle de l'entreprise de l'employé
    private RegleEntreprise getRegle(Employe employe) {
        if (employe.getEntreprise() == null) return null;
        return regleDAO.findByEntrepriseId(employe.getEntreprise().getId());
    }

    // Arrondi à 2 décimales
    private Double arrondir(Double valeur) {
        return Math.round(valeur * 100.0) / 100.0;
    }
}
