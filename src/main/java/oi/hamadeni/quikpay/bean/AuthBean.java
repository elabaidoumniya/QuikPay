package oi.hamadeni.quikpay.bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import jakarta.ejb.EJB;
import oi.hamadeni.quikpay.dao.UtilisateurDAO;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.enums.Role;
import oi.hamadeni.quikpay.service.PasswordService;

import java.io.Serializable;

@Named("authBean")
@SessionScoped
public class AuthBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private UtilisateurDAO  utilisateurDAO;
    @EJB private PasswordService passwordService;

    private String email    = "";
    private String password = "";
    private String erreur   = "";

    private String forgotEmail   = "";
    private String forgotMessage = "";
    private boolean forgotSent   = false;

    private String resetToken          = "";
    private String nouveauMotDePasse   = "";
    private String confirmMotDePasse   = "";
    private String resetErreur         = "";
    private String resetSucces         = "";
    private boolean tokenValide        = false;

    private Utilisateur utilisateurConnecte;


    public String login() {
        erreur = "";

        try {
            utilisateurConnecte = utilisateurDAO.findByEmail(email);

            if (utilisateurConnecte == null) {
                erreur = "Email ou mot de passe incorrect.";
                return null;
            }

            // Vérifie le mot de passe (hash SHA-256 ou clair selon migration)
            boolean motDePasseOk = passwordService.verifier(password,
                    utilisateurConnecte.getPassword());

            // Fallback pour les mots de passe en clair non migrés
            if (!motDePasseOk) {
                motDePasseOk = utilisateurConnecte.getPassword().equals(password);
            }

            if (!motDePasseOk) {
                erreur = "Email ou mot de passe incorrect.";
                utilisateurConnecte = null;
                return null;
            }

            Role role = utilisateurConnecte.getRole();

            if (Role.Admin != role && utilisateurConnecte.getEntreprise() == null) {
                erreur = "Votre compte n'est pas associé à une entreprise.";
                utilisateurConnecte = null;
                return null;
            }

            // Stocke en session
            HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                    .getExternalContext().getSession(true);
            session.setAttribute("utilisateurConnecte", utilisateurConnecte);

            // Redirige selon le rôle
            return switch (role) {
                case RH    -> "/rh/dashboard.xhtml?faces-redirect=true";
                case Admin -> "/admin/dashboard.xhtml?faces-redirect=true";
                default    -> "/employe/dashboard.xhtml?faces-redirect=true";
            };

        } catch (Exception e) {
            e.printStackTrace();
            erreur = "Erreur de connexion. Veuillez réessayer.";
            return null;
        }
    }

    public String logout() {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                .getExternalContext().getSession(false);
        if (session != null) session.invalidate();

        utilisateurConnecte = null;
        email    = "";
        password = "";
        erreur   = "";

        return "/login.xhtml?faces-redirect=true";
    }

    public String demanderReset() {
        forgotMessage = "";
        forgotSent    = false;

        if (forgotEmail == null || forgotEmail.isBlank()) {
            forgotMessage = "Veuillez saisir votre adresse email.";
            return null;
        }

        String appBaseUrl = FacesContext.getCurrentInstance()
                .getExternalContext().getRequestContextPath();

        // Délègue au service (asynchrone — ne bloque pas)
        passwordService.demanderReset(forgotEmail, appBaseUrl);

        forgotSent = true;
        forgotMessage = "Si cet email est enregistré, vous recevrez " +
                "un lien de réinitialisation sous quelques minutes.";
        return null; // Reste sur la même page
    }

    public void validerTokenDepuisUrl() {
        if (resetToken == null || resetToken.isBlank()) {
            tokenValide = false;
            resetErreur = "Lien invalide ou manquant.";
            return;
        }
        tokenValide = passwordService.tokenValide(resetToken);
        if (!tokenValide) {
            resetErreur = "Ce lien de réinitialisation est expiré ou invalide. " +
                    "Veuillez faire une nouvelle demande.";
        }
        // ✅ Stocker en session pour survivre au POST
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                .getExternalContext().getSession(true);
        session.setAttribute("resetToken", resetToken);
    }


    public String reinitialiserMotDePasse() {
        resetErreur = "";
        resetSucces = "";

        if (resetToken == null || resetToken.isBlank()) {
            HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                    .getExternalContext().getSession(false);
            if (session != null) {
                resetToken = (String) session.getAttribute("resetToken");
            }
        }
        // Validation côté serveur
        if (nouveauMotDePasse == null || nouveauMotDePasse.isBlank()) {
            resetErreur = "Veuillez saisir un nouveau mot de passe.";
            return null;
        }

        if (!nouveauMotDePasse.equals(confirmMotDePasse)) {
            resetErreur = "Les mots de passe ne correspondent pas.";
            return null;
        }

        String erreurComplexite = passwordService.messageErreurMotDePasse(nouveauMotDePasse);
        if (erreurComplexite != null) {
            resetErreur = erreurComplexite;
            return null;
        }

        try {
            boolean succes = passwordService.reinitialiserMotDePasse(
                    resetToken, nouveauMotDePasse);

            if (!succes) {
                resetErreur = "Ce lien a expiré. Veuillez faire une nouvelle demande.";
                tokenValide = false;
                return null;
            }

            resetSucces = "Mot de passe réinitialisé avec succès ! Vous pouvez maintenant vous connecter.";
            nouveauMotDePasse = "";
            confirmMotDePasse = "";
            return null; // Reste sur la page pour afficher le succès

        } catch (IllegalArgumentException e) {
            resetErreur = e.getMessage();
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            resetErreur = "Une erreur est survenue. Veuillez réessayer.";
            return null;
        }
    }


    public String allerAuLogin() {
        resetToken          = "";
        nouveauMotDePasse   = "";
        confirmMotDePasse   = "";
        resetErreur         = "";
        resetSucces         = "";
        return "/login.xhtml?faces-redirect=true";
    }


    public String getEmail()                              { return email; }
    public void   setEmail(String e)                      { this.email = e; }

    public String getPassword()                           { return password; }
    public void   setPassword(String p)                   { this.password = p; }

    public String getErreur()                             { return erreur; }

    public String getForgotEmail()                        { return forgotEmail; }
    public void   setForgotEmail(String fe)               { this.forgotEmail = fe; }

    public String getForgotMessage()                      { return forgotMessage; }
    public boolean isForgotSent()                         { return forgotSent; }

    public String getResetToken()                         { return resetToken; }
    public void   setResetToken(String rt)                { this.resetToken = rt; }

    public String getNouveauMotDePasse()                  { return nouveauMotDePasse; }
    public void   setNouveauMotDePasse(String nmp)        { this.nouveauMotDePasse = nmp; }

    public String getConfirmMotDePasse()                  { return confirmMotDePasse; }
    public void   setConfirmMotDePasse(String cmp)        { this.confirmMotDePasse = cmp; }

    public String getResetErreur()                        { return resetErreur; }
    public String getResetSucces()                        { return resetSucces; }
    public boolean isTokenValide()                        { return tokenValide; }

    public Utilisateur getUtilisateurConnecte()           { return utilisateurConnecte; }
}