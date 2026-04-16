package oi.hamadeni.quikpay.bean;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import oi.hamadeni.quikpay.dao.CompteBancaireDAO;
import oi.hamadeni.quikpay.dao.RegleDAO;
import oi.hamadeni.quikpay.dao.TransactionDAO;
import oi.hamadeni.quikpay.entity.CompteBancaire;
import oi.hamadeni.quikpay.entity.Employe;
import oi.hamadeni.quikpay.entity.RegleEntreprise;
import oi.hamadeni.quikpay.entity.Transaction;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.enums.Role;
import oi.hamadeni.quikpay.service.RetraitService;
import oi.hamadeni.quikpay.service.RetraitService.ResultatRetrait;
import oi.hamadeni.quikpay.service.SalaireService;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named("demandeRetraitBean")
@RequestScoped
public class DemandeRetraitBean implements Serializable {

    private static final long serialVersionUID = 1L;

    // ─── Constante frais de service ──────────────────────────────
    private static final Double FRAIS_SERVICE = 10.0;

    @Inject
    private AuthBean authBean;

    // ─── EJBs ────────────────────────────────────────────────────
    @EJB
    private RetraitService retraitService;

    @EJB
    private SalaireService salaireService;

    @EJB
    private CompteBancaireDAO compteBancaireDAO;

    @EJB
    private TransactionDAO transactionDAO;

    @EJB
    private RegleDAO regleDAO;

    // ─── Données du formulaire ────────────────────────────────────
    private Double montantDemande;

    // ─── Données de l'employé connecté ───────────────────────────
    private Employe employe;

    // ─── Données affichées sur la page ───────────────────────────
    private Double  salaireNet;
    private Double  salaireGagne;
    private Double  salaireRetirable;
    private Integer nbRetraitsRestants;

    // ─── Règles entreprise ───────────────────────────────────────
    private Double pourcentageSalaireMax;
    private Double plafondMontantRetrait;

    // ─── Compte principal de l'employé ───────────────────────────
    private CompteBancaire comptePrincipal;

    // ─── Dernières transactions ───────────────────────────────────
    private List<Transaction> dernieresTransactions = new ArrayList<>();

    // ────────────────────────────────────────────────────────────
    // INIT
    // ────────────────────────────────────────────────────────────
    @PostConstruct
    public void init() {
        // ── Récupérer l'utilisateur depuis la session ─────────────
//        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
//                .getExternalContext()
//                .getSession(false);

//        if (session == null) return;

        Utilisateur utilisateur = authBean.getUtilisateurConnecte();

        if (utilisateur == null) return;

        // ── Vérifier que le rôle est bien EMPLOYE ─────────────────
        if (!Role.Employe.equals(utilisateur.getRole())) return;

        employe = (Employe) utilisateur;

        // ── Calculs salaire ───────────────────────────────────────
        salaireNet         = salaireService.getSalaireNet(employe);
        salaireGagne       = salaireService.getSalaireGagne(employe);
        salaireRetirable   = salaireService.getSalaireRetirable(employe);
        nbRetraitsRestants = salaireService.getNbRetraitsRestants(employe);

        // ── Règles entreprise ─────────────────────────────────────
        if (employe.getEntreprise() != null) {
            RegleEntreprise regle = regleDAO
                    .findByEntrepriseId(employe.getEntreprise().getId());
            if (regle != null) {
                pourcentageSalaireMax = regle.getPourcentageSalaireMax();
                plafondMontantRetrait = regle.getPlafondMontantRetrait();
            }
        }

        // ── Compte principal ──────────────────────────────────────
        comptePrincipal = compteBancaireDAO
                .findComptePrincipalByEmployeId(employe.getId());

        // ── 5 dernières transactions ──────────────────────────────
        if (comptePrincipal != null) {
            dernieresTransactions = transactionDAO
                    .findDernieresByCompteId(comptePrincipal.getId(), 5);
        }
    }

    // ────────────────────────────────────────────────────────────
    // ACTION : SOUMETTRE LA DEMANDE DE RETRAIT
    // ────────────────────────────────────────────────────────────
    public String soumettreRetrait() {
        FacesContext fc = FacesContext.getCurrentInstance();

        // ── Validations ───────────────────────────────────────────
        if (montantDemande == null || montantDemande <= 0) {
            fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "Erreur", "Le montant doit être supérieur à 0."));
            return null;
        }

        if (montantDemande > salaireRetirable) {
            fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "Erreur", "Le montant dépasse votre salaire retirable de "
                    + salaireRetirable + " DH."));
            return null;
        }

        if (nbRetraitsRestants <= 0) {
            fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "Erreur", "Vous avez atteint le nombre maximum de retraits ce mois."));
            return null;
        }

        if (comptePrincipal == null) {
            fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "Erreur", "Aucun compte principal trouvé. Contactez votre RH."));
            return null;
        }

        // ── Appel service retrait ─────────────────────────────────
        ResultatRetrait resultat = retraitService
                .demanderRetrait(employe, montantDemande);

        // ── Message selon résultat ────────────────────────────────
        switch (resultat) {
            case TRANSFERE -> {
                fc.addMessage(null, new FacesMessage(
                        FacesMessage.SEVERITY_INFO,
                        "✅ Succès",
                        "Votre retrait de " + montantDemande +
                                " DH a été transféré avec succès."));
                montantDemande     = null;
                salaireRetirable   = salaireService.getSalaireRetirable(employe);
                nbRetraitsRestants = salaireService.getNbRetraitsRestants(employe);
                if (comptePrincipal != null) {
                    dernieresTransactions = transactionDAO
                            .findDernieresByCompteId(comptePrincipal.getId(), 5);
                }
            }
            case EN_ATTENTE_VALIDATION_RH -> {
                fc.addMessage(null, new FacesMessage(
                        FacesMessage.SEVERITY_WARN,
                        "⏳ En attente",
                        "Votre demande de " + montantDemande +
                                " DH est en attente de validation RH."));
                montantDemande = null;
                if (comptePrincipal != null) {
                    dernieresTransactions = transactionDAO
                            .findDernieresByCompteId(comptePrincipal.getId(), 5);
                }
            }
            case VIREMENT_ECHOUE -> fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "❌ Échec virement",
                    "Le virement a échoué. Veuillez réessayer ou contacter votre RH."));

            case REFUSE -> fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "🚫 Refusé",
                    "Retrait non autorisé. Vérifiez le montant ou vos retraits restants."));

            case COMPTE_INTROUVABLE -> fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "❌ Erreur",
                    "Aucun compte principal trouvé. Contactez votre RH."));

            case REGLE_INTROUVABLE -> fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "❌ Erreur",
                    "Règles entreprise introuvables. Contactez votre administrateur."));
        }

        return null;
    }

    // ────────────────────────────────────────────────────────────
    // GETTERS & SETTERS
    // ────────────────────────────────────────────────────────────
    public Double getMontantDemande()                      { return montantDemande; }
    public void setMontantDemande(Double montantDemande)   { this.montantDemande = montantDemande; }

    public Employe getEmploye()                            { return employe; }
    public Double getSalaireNet()                          { return salaireNet; }
    public Double getSalaireGagne()                        { return salaireGagne; }
    public Double getSalaireRetirable()                    { return salaireRetirable; }
    public Integer getNbRetraitsRestants()                 { return nbRetraitsRestants; }
    public CompteBancaire getComptePrincipal()             { return comptePrincipal; }
    public List<Transaction> getDernieresTransactions()    { return dernieresTransactions; }
    public Double getPourcentageSalaireMax()               { return pourcentageSalaireMax; }
    public Double getPlafondMontantRetrait()               { return plafondMontantRetrait; }
    public Double getFraisService()                        { return FRAIS_SERVICE; }

    public Double getTotalADeduire() {
        if (montantDemande == null) return FRAIS_SERVICE;
        return montantDemande + FRAIS_SERVICE;
    }

    public String getNomComplet() {
        if (employe == null) return "";
        return employe.getPrenom() + " " + employe.getNom();
    }

    public boolean isRetraitImpossible() {
        return nbRetraitsRestants == null
                || nbRetraitsRestants <= 0
                || salaireRetirable == null
                || salaireRetirable <= 0
                || comptePrincipal == null;
    }
    public Double getPourcentageRetirable() {
        if (salaireGagne == null || salaireGagne <= 0) return 0.0;
        double pourcentage = (salaireRetirable / salaireGagne) * 100;
        return Math.min(pourcentage, 100.0); // jamais > 100%
    }
}