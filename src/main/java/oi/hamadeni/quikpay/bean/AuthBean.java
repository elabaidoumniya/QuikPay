package oi.hamadeni.quikpay.bean;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import oi.hamadeni.quikpay.dao.UtilisateurDAO;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.enums.Role;
import oi.hamadeni.quikpay.service.JwtService;
import oi.hamadeni.quikpay.service.PasswordService;
import oi.hamadeni.quikpay.util.CookieUtil;
import oi.hamadeni.quikpay.dao.PasswordResetTokenDAO;
import oi.hamadeni.quikpay.entity.PasswordResetToken;
import java.io.Serializable;
import java.time.LocalDateTime;
/**
 * Bean d'authentification — JWT + cookies HttpOnly.
 *
 * Changements vs version session :
 *  - @RequestScoped au lieu de @SessionScoped (stateless)
 *  - login() → génère access + refresh token dans cookies HttpOnly
 *  - logout() → supprime les deux cookies
 *  - getUtilisateurConnecte() → lit depuis le request attribute (injecté par JwtFilter)
 *  - Plus de session.setAttribute("utilisateurConnecte", ...)
 */
@Named("authBean")
@RequestScoped
public class AuthBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private UtilisateurDAO  utilisateurDAO;
    @EJB private PasswordService passwordService;
    @EJB private JwtService      jwtService;

    // ── Champs formulaire login ───────────────────────────────
    private String email    = "";
    private String password = "";
    private String erreur   = "";

    // ── Champs forgot password ────────────────────────────────
    private String  forgotEmail   = "";
    private String  forgotMessage = "";
    private boolean forgotSent    = false;

    // ── Champs reset password ─────────────────────────────────
    private String  resetToken        = "";
    private String  nouveauMotDePasse = "";
    private String  confirmMotDePasse = "";
    private String  resetErreur       = "";
    private String  resetSucces       = "";
    private boolean tokenValide       = false;

    // ─────────────────────────────────────────────────────────
    // LOGIN
    // ─────────────────────────────────────────────────────────

    public String login() {
        erreur = "";
        try {
            Utilisateur u = utilisateurDAO.findByEmail(email);

            if (u == null) {
                erreur = "Email ou mot de passe incorrect.";
                return null;
            }

            // Vérification mot de passe (hash SHA-256 + fallback clair)
            boolean ok = passwordService.verifier(password, u.getPassword());
            if (!ok) ok = u.getPassword().equals(password); // fallback migration

            if (!ok) {
                erreur = "Email ou mot de passe incorrect.";
                return null;
            }

            if (!u.isActif()) {
                erreur = "Votre compte n'est pas encore activé.";
                return null;
            }

            if (u.getRole() != Role.Admin && u.getEntreprise() == null) {
                erreur = "Votre compte n'est pas associé à une entreprise.";
                return null;
            }

            // ── Générer les tokens ────────────────────────────
            String accessToken = jwtService.genererAccessToken(u.getId(), u.getEmail(), u.getRole());
            String refreshToken = jwtService.genererRefreshToken(u.getId());

// Poser les cookies
            HttpServletResponse response = (HttpServletResponse) FacesContext.getCurrentInstance()
                    .getExternalContext().getResponse();
            CookieUtil.setCookie(response, JwtService.ACCESS_COOKIE, accessToken, 900); // 15 min
            CookieUtil.setCookie(response, JwtService.REFRESH_COOKIE, refreshToken, 604800); // 7 jours
            // ── Redirection selon rôle ────────────────────────
            return switch (u.getRole()) {
                case RH      -> "/rh/dashboard.xhtml?faces-redirect=true";
                case Admin   -> "/admin/dashboard.xhtml?faces-redirect=true";
                default      -> "/employe/dashboard.xhtml?faces-redirect=true";
            };

        } catch (Exception e) {
            e.printStackTrace();
            erreur = "Erreur de connexion. Veuillez réessayer.";
            return null;
        }
    }

    // ─────────────────────────────────────────────────────────
    // LOGOUT
    // ─────────────────────────────────────────────────────────

    public String logout() {
        HttpServletResponse response = httpResponse();
        CookieUtil.deleteCookie(response, JwtService.ACCESS_COOKIE);
        CookieUtil.deleteCookie(response, JwtService.REFRESH_COOKIE);

        email    = "";
        password = "";
        erreur   = "";

        return "/login.xhtml?faces-redirect=true";
    }

    // ─────────────────────────────────────────────────────────
    // UTILISATEUR CONNECTÉ (depuis attribut request injecté par JwtFilter)
    // ─────────────────────────────────────────────────────────

    /**
     * Retourne l'utilisateur connecté en lisant le userId injecté
     * par le JwtFilter dans les attributs de la request.
     * Plus besoin de session.
     */
    public Utilisateur getUtilisateurConnecte() {
        Object userId = httpRequest().getAttribute("jwt_userId");
        if (userId == null) return null;
        return utilisateurDAO.findById((Long) userId);
    }

    public String getEmailConnecte() {
        Object email = httpRequest().getAttribute("jwt_email");
        return email != null ? (String) email : "";
    }

    public String getRoleConnecte() {
        Object role = httpRequest().getAttribute("jwt_role");
        return role != null ? (String) role : "";
    }

    // ─────────────────────────────────────────────────────────
    // FORGOT PASSWORD
    // ─────────────────────────────────────────────────────────

    public String demanderReset() {
        forgotMessage = "";
        forgotSent    = false;

        if (forgotEmail == null || forgotEmail.isBlank()) {
            forgotMessage = "Veuillez saisir votre adresse email.";
            return null;
        }

        String appBaseUrl = FacesContext.getCurrentInstance()
                .getExternalContext().getRequestContextPath();

        passwordService.demanderReset(forgotEmail, appBaseUrl);

        forgotSent    = true;
        forgotMessage = "Si cet email est enregistré, vous recevrez "
                + "un lien de réinitialisation sous quelques minutes.";
        return null;
    }

    // ─────────────────────────────────────────────────────────
    // RESET PASSWORD
    // ─────────────────────────────────────────────────────────

    public void validerTokenDepuisUrl() {
        System.out.println("=== validerTokenDepuisUrl() ===");
        System.out.println("Token reçu: [" + resetToken + "]");

        if (resetToken == null || resetToken.isBlank()) {
            tokenValide = false;
            resetErreur = "Lien invalide ou manquant.";
            return;
        }

        // Vérification directe en base
        PasswordResetToken token = passwordService.trouverTokenValide(resetToken);
        System.out.println("Token trouvé en base: " + (token != null));
        if (token != null) {
            System.out.println("ExpiresAt: " + token.getExpiresAt());
            System.out.println("Now: " + LocalDateTime.now());
            System.out.println("isValide: " + token.isValide());
        }

        tokenValide = passwordService.tokenValide(resetToken);
        System.out.println("tokenValide = " + tokenValide);

        if (!tokenValide) {
            resetErreur = "Ce lien de réinitialisation est expiré ou invalide. "
                    + "Veuillez faire une nouvelle demande.";
        }
    }

    public String reinitialiserMotDePasse() {
        System.out.println("=== reinitialiserMotDePasse() ===");
        System.out.println("Token: " + resetToken);
        System.out.println("Nouveau mot de passe: " + nouveauMotDePasse);
        System.out.println("Confirmation: " + confirmMotDePasse);

        resetErreur = "";
        resetSucces = "";

        if (resetToken == null || resetToken.isBlank()) {
            resetErreur = "Token manquant. Veuillez refaire une demande.";
            return null;
        }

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
            boolean succes = passwordService.reinitialiserMotDePasse(resetToken, nouveauMotDePasse);
            System.out.println("Réinitialisation réussie: " + succes);

            if (!succes) {
                resetErreur = "Ce lien a expiré. Veuillez faire une nouvelle demande.";
                tokenValide = false;
                return null;
            }

            resetSucces = "Mot de passe réinitialisé avec succès ! Vous pouvez maintenant vous connecter.";
            nouveauMotDePasse = "";
            confirmMotDePasse = "";
            tokenValide = false;

        } catch (IllegalArgumentException e) {
            resetErreur = e.getMessage();
            System.out.println("Erreur: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            resetErreur = "Une erreur est survenue : " + e.getMessage();
        }
        return null;
    }


    public String allerAuLogin() {
        resetToken        = "";
        nouveauMotDePasse = "";
        confirmMotDePasse = "";
        resetErreur       = "";
        resetSucces       = "";
        return "/login.xhtml?faces-redirect=true";
    }

    // ─────────────────────────────────────────────────────────
    // HELPERS PRIVÉS
    // ─────────────────────────────────────────────────────────

    private HttpServletResponse httpResponse() {
        return (HttpServletResponse) FacesContext.getCurrentInstance()
                .getExternalContext().getResponse();
    }

    private HttpServletRequest httpRequest() {
        return (HttpServletRequest) FacesContext.getCurrentInstance()
                .getExternalContext().getRequest();
    }

    // ─────────────────────────────────────────────────────────
    // GETTERS & SETTERS
    // ─────────────────────────────────────────────────────────

    public String  getEmail()                           { return email; }
    public void    setEmail(String v)                   { this.email = v; }
    public String  getPassword()                        { return password; }
    public void    setPassword(String v)                { this.password = v; }
    public String  getErreur()                          { return erreur; }

    public String  getForgotEmail()                     { return forgotEmail; }
    public void    setForgotEmail(String v)             { this.forgotEmail = v; }
    public String  getForgotMessage()                   { return forgotMessage; }
    public boolean isForgotSent()                       { return forgotSent; }

    public String  getResetToken()                      { return resetToken; }
    public void    setResetToken(String v)              { this.resetToken = v; }
    public String  getNouveauMotDePasse()               { return nouveauMotDePasse; }
    public void    setNouveauMotDePasse(String v)       { this.nouveauMotDePasse = v; }
    public String  getConfirmMotDePasse()               { return confirmMotDePasse; }
    public void    setConfirmMotDePasse(String v)       { this.confirmMotDePasse = v; }
    public String  getResetErreur()                     { return resetErreur; }
    public String  getResetSucces()                     { return resetSucces; }
    public boolean isTokenValide()                      { return tokenValide; }
}
