package oi.hamadeni.quikpay.bean;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import oi.hamadeni.quikpay.dao.CompteBancaireDAO;
import oi.hamadeni.quikpay.dao.EmployeDAO;
import oi.hamadeni.quikpay.entity.CompteBancaire;
import oi.hamadeni.quikpay.entity.Employe;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.enums.Role;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Named("compteBancaireBean")
@RequestScoped // ← WAS @RequestScoped — le bean mourait entre le rendu et le submit Ajax
public class CompteBancaireBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private AuthBean authBean;

    @EJB
    private CompteBancaireDAO compteBancaireDAO;

    // ─── Employé connecté ─────────────────────────────────────
    private Employe employe;
    @EJB
    private EmployeDAO employeDAO;

    // ─── Liste des comptes ────────────────────────────────────
    private List<CompteBancaire> comptes = new ArrayList<>();

    // ─── Formulaire nouveau compte ────────────────────────────
    private String  nouveauIban;
    private String  nouveauBicSwift;
    private String  nouveauTitulaire;
    private String  nouveauNomBanque;
    private boolean afficherFormulaire = false;

    // ─── Message feedback ─────────────────────────────────────
    private String  message;
    private boolean messageErreur;

    // ────────────────────────────────────────────────────────────
    // INIT
    // ────────────────────────────────────────────────────────────
    @PostConstruct
    public void init() {
        rechercherEmploye();
        chargerComptes();
    }

    // ────────────────────────────────────────────────────────────
    // RECHERCHE EMPLOYE EN SESSION
    // ────────────────────────────────────────────────────────────
    private void rechercherEmploye() {
        try {
//            HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
//                    .getExternalContext().getSession(false);
//
//            if (session == null) {
//                System.out.println("[CompteBancaireBean] Session null !");
//                return;
//            }

            Utilisateur utilisateur = authBean.getUtilisateurConnecte();

            if (utilisateur == null) {
                System.out.println("[CompteBancaireBean] Aucun utilisateur en session !");
                return;
            }

            System.out.println("[CompteBancaireBean] Utilisateur trouvé : "
                    + utilisateur.getEmail() + " / role=" + utilisateur.getRole());

            if (!Role.Employe.equals(utilisateur.getRole())) {
                System.out.println("[CompteBancaireBean] Rôle non Employé : " + utilisateur.getRole());
                return;
            }

            employe = (Employe) utilisateur;
            System.out.println("[CompteBancaireBean] Employé chargé : id=" + employe.getId());

        } catch (Exception e) {
            System.out.println("[CompteBancaireBean] Erreur init : " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ────────────────────────────────────────────────────────────
    // CHARGER LES COMPTES
    // ────────────────────────────────────────────────────────────
    public void chargerComptes() {
        if (employe == null) return;
        comptes = compteBancaireDAO.findByEmployeId(employe.getId());
    }

    // ────────────────────────────────────────────────────────────
    // ACTION : AFFICHER / CACHER FORMULAIRE
    // ────────────────────────────────────────────────────────────
    public void toggleFormulaire() {
        afficherFormulaire = !afficherFormulaire;
        nouveauIban       = null;
        nouveauBicSwift   = null;
        nouveauTitulaire  = null;
        nouveauNomBanque  = null;
        message           = null;
    }

    // ────────────────────────────────────────────────────────────
    // ACTION : AJOUTER UN NOUVEAU COMPTE
    // ────────────────────────────────────────────────────────────
    public void ajouterCompte() {
        message = null;

        // ── Vérification session ──────────────────────────────
        if (employe == null) {
            // Tentative de récupération depuis la session
            rechercherEmploye();
        }

        if (employe == null) {
            message       = "Session expirée. Veuillez vous reconnecter.";
            messageErreur = true;
            System.out.println("[CompteBancaireBean] ajouterCompte() : employe est null !");
            return;
        }

        // ── Validation champs obligatoires ────────────────────
        if (nouveauIban == null || nouveauIban.trim().isEmpty()) {
            message       = "L'IBAN est obligatoire.";
            messageErreur = true;
            return;
        }
        if (nouveauBicSwift == null || nouveauBicSwift.trim().isEmpty()) {
            message       = "Le BIC/SWIFT est obligatoire.";
            messageErreur = true;
            return;
        }
        if (nouveauTitulaire == null || nouveauTitulaire.trim().isEmpty()) {
            message       = "Le titulaire est obligatoire.";
            messageErreur = true;
            return;
        }
        if (nouveauNomBanque == null || nouveauNomBanque.trim().isEmpty()) {
            message       = "Le nom de la banque est obligatoire.";
            messageErreur = true;
            return;
        }

        try {
            // ── Validation IBAN unique ────────────────────────
            String ibanNormalise = nouveauIban.trim().toUpperCase();
            if (compteBancaireDAO.existsByIban(ibanNormalise)) {
                message       = "Cet IBAN existe déjà.";
                messageErreur = true;
                return;
            }

            // ── Créer le compte en attente de validation ──────
            CompteBancaire compte = new CompteBancaire(
                    ibanNormalise,
                    nouveauBicSwift.trim().toUpperCase(),
                    nouveauTitulaire.trim(),
                    nouveauNomBanque.trim(),
                    false,   // estPrincipal
                    false,   // estValide → en attente RH
                    LocalDate.now()
            );
            compte.setEmploye(employe);
            compteBancaireDAO.save(compte);

            System.out.println("[CompteBancaireBean] Compte sauvegardé pour employé id=" + employe.getId());

            message       = "Votre compte a été soumis et est en attente de validation RH.";
            messageErreur = false;

            // ── Réinitialiser et rafraîchir ───────────────────
            afficherFormulaire = false;
            nouveauIban        = null;
            nouveauBicSwift    = null;
            nouveauTitulaire   = null;
            nouveauNomBanque   = null;
            chargerComptes();

        } catch (Exception e) {
            message       = "Erreur lors de l'ajout : " + e.getMessage();
            messageErreur = true;
            System.out.println("[CompteBancaireBean] Exception : " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ────────────────────────────────────────────────────────────
    // ACTION : DÉFINIR COMME PRINCIPAL
    // ────────────────────────────────────────────────────────────
    public void definirComPrincipal(CompteBancaire compte) {
        message = null;

        if (!compte.getEstValide()) {
            message       = "Ce compte n'est pas encore validé par le RH.";
            messageErreur = true;
            return;
        }

        try {
            compteBancaireDAO.resetComptePrincipal(employe.getId());
            compte.setEstPrincipal(true);
            compteBancaireDAO.update(compte);

            message       = compte.getNomBanque() + " est maintenant votre compte principal.";
            messageErreur = false;
            chargerComptes();
        } catch (Exception e) {
            message       = "Erreur : " + e.getMessage();
            messageErreur = true;
        }
    }

    // ────────────────────────────────────────────────────────────
    // GETTERS & SETTERS
    // ────────────────────────────────────────────────────────────
    public Employe getEmploye()                          { return employe; }
    public List<CompteBancaire> getComptes()             { return comptes; }
    public boolean isAfficherFormulaire()                { return afficherFormulaire; }
    public String  getMessage()                          { return message; }
    public boolean isMessageErreur()                     { return messageErreur; }
    public void    clearMessage()                        { this.message = null; }

    public String getNouveauIban()                       { return nouveauIban; }
    public void setNouveauIban(String v)                 { this.nouveauIban = v; }

    public String getNouveauBicSwift()                   { return nouveauBicSwift; }
    public void setNouveauBicSwift(String v)             { this.nouveauBicSwift = v; }

    public String getNouveauTitulaire()                  { return nouveauTitulaire; }
    public void setNouveauTitulaire(String v)            { this.nouveauTitulaire = v; }

    public String getNouveauNomBanque()                  { return nouveauNomBanque; }
    public void setNouveauNomBanque(String v)            { this.nouveauNomBanque = v; }
}
