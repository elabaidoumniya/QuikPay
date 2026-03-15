package oi.hamadeni.quikpay.bean;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import oi.hamadeni.quikpay.dao.CompteBancaireDAO;
import oi.hamadeni.quikpay.entity.CompteBancaire;
import oi.hamadeni.quikpay.entity.Employe;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.enums.Role;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Named("compteBancaireBean")
@RequestScoped
public class CompteBancaireBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private CompteBancaireDAO compteBancaireDAO;

    // ─── Employé connecté ─────────────────────────────────────
    private Employe employe;

    // ─── Liste des comptes ────────────────────────────────────
    private List<CompteBancaire> comptes = new ArrayList<>();

    // ─── Formulaire nouveau compte ────────────────────────────
    private String  nouveauIban;
    private String  nouveauBicSwift;
    private String  nouveauTitulaire;
    private String  nouveauNomBanque;
    private boolean afficherFormulaire = false;

    // ────────────────────────────────────────────────────────────
    // INIT
    // ────────────────────────────────────────────────────────────
    @PostConstruct
    public void init() {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                .getExternalContext().getSession(false);

        if (session == null) return;

        Utilisateur utilisateur = (Utilisateur) session
                .getAttribute("utilisateurConnecte");

        if (utilisateur == null) return;
        if (!Role.Employe.equals(utilisateur.getRole())) return;

        employe = (Employe) utilisateur;
        chargerComptes();
    }

    // ────────────────────────────────────────────────────────────
    // CHARGER LES COMPTES
    // ────────────────────────────────────────────────────────────
    private void chargerComptes() {
        if (employe == null) return;
        comptes = compteBancaireDAO.findByEmployeId(employe.getId());
    }

    // ────────────────────────────────────────────────────────────
    // ACTION : AFFICHER / CACHER FORMULAIRE
    // ────────────────────────────────────────────────────────────
    public void toggleFormulaire() {
        afficherFormulaire = !afficherFormulaire;
        // Réinitialiser les champs
        nouveauIban       = null;
        nouveauBicSwift   = null;
        nouveauTitulaire  = null;
        nouveauNomBanque  = null;
    }

    // ────────────────────────────────────────────────────────────
    // ACTION : AJOUTER UN NOUVEAU COMPTE
    // ────────────────────────────────────────────────────────────
    public void ajouterCompte() {
        FacesContext fc = FacesContext.getCurrentInstance();

        // ── Validation IBAN unique ────────────────────────────
        if (compteBancaireDAO.existsByIban(nouveauIban)) {
            fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "Erreur", "Cet IBAN existe déjà."));
            return;
        }

        // ── Créer le compte en attente de validation ──────────
        // estValide = false → RH doit valider
        // estPrincipal = false → pas principal par défaut
        CompteBancaire compte = new CompteBancaire(
                nouveauIban.trim().toUpperCase(),
                nouveauBicSwift.trim().toUpperCase(),
                nouveauTitulaire.trim(),
                nouveauNomBanque.trim(),
                false,          // estPrincipal
                false,          // estValide → en attente RH
                LocalDate.now()
        );
        compte.setEmploye(employe);
        compteBancaireDAO.save(compte);

        fc.addMessage(null, new FacesMessage(
                FacesMessage.SEVERITY_INFO,
                "✅ Compte ajouté",
                "Votre compte a été soumis et est en attente de validation RH."));

        // ── Réinitialiser et rafraîchir ───────────────────────
        afficherFormulaire = false;
        nouveauIban        = null;
        nouveauBicSwift    = null;
        nouveauTitulaire   = null;
        nouveauNomBanque   = null;
        chargerComptes();
    }

    // ────────────────────────────────────────────────────────────
    // ACTION : DÉFINIR COMME PRINCIPAL
    // ────────────────────────────────────────────────────────────
    public void definirComPrincipal(CompteBancaire compte) {
        FacesContext fc = FacesContext.getCurrentInstance();

        // ── Vérifier que le compte est validé ─────────────────
        if (!compte.getEstValide()) {
            fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_WARN,
                    "Non autorisé",
                    "Ce compte n'est pas encore validé par le RH."));
            return;
        }

        // ── Désactiver l'ancien principal ─────────────────────
        compteBancaireDAO.resetComptePrincipal(employe.getId());

        // ── Définir le nouveau principal ──────────────────────
        compte.setEstPrincipal(true);
        compteBancaireDAO.update(compte);

        fc.addMessage(null, new FacesMessage(
                FacesMessage.SEVERITY_INFO,
                "✅ Compte principal mis à jour",
                compte.getNomBanque() + " est maintenant votre compte principal."));

        chargerComptes();
    }

    // ────────────────────────────────────────────────────────────
    // GETTERS & SETTERS
    // ────────────────────────────────────────────────────────────
    public Employe getEmploye()                          { return employe; }
    public List<CompteBancaire> getComptes()             { return comptes; }
    public boolean isAfficherFormulaire()                { return afficherFormulaire; }

    public String getNouveauIban()                       { return nouveauIban; }
    public void setNouveauIban(String v)                 { this.nouveauIban = v; }

    public String getNouveauBicSwift()                   { return nouveauBicSwift; }
    public void setNouveauBicSwift(String v)             { this.nouveauBicSwift = v; }

    public String getNouveauTitulaire()                  { return nouveauTitulaire; }
    public void setNouveauTitulaire(String v)            { this.nouveauTitulaire = v; }

    public String getNouveauNomBanque()                  { return nouveauNomBanque; }
    public void setNouveauNomBanque(String v)            { this.nouveauNomBanque = v; }
}