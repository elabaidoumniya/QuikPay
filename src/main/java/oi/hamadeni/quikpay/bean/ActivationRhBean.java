package oi.hamadeni.quikpay.bean;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import oi.hamadeni.quikpay.dao.RhInvitationTokenDAO;
import oi.hamadeni.quikpay.dao.UtilisateurDAO;
import oi.hamadeni.quikpay.entity.RhInvitationToken;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.service.PasswordService;
import oi.hamadeni.quikpay.entity.Entreprise;
import java.io.Serializable;

@Named("activationRhBean")
@SessionScoped  // ← CHANGÉ de RequestScoped à SessionScoped
public class ActivationRhBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private RhInvitationTokenDAO tokenDAO;
    @EJB private UtilisateurDAO       utilisateurDAO;
    @EJB private PasswordService      passwordService;

    private String  token;
    private String  motDePasse        = "";
    private String  confirmMotDePasse = "";
    private String  erreur            = "";
    private String  succes            = "";
    private boolean tokenValide       = false;
    private String  nomCompletRH      = "";
    private String  nomEntreprise     = "";

    public void validerToken() {
        // Si déjà validé, ne pas re-valider
        if (tokenValide && nomCompletRH != null && !nomCompletRH.isEmpty()) {
            System.out.println("=== TOKEN DÉJÀ VALIDÉ EN SESSION ===");
            return;
        }

        if (token == null || token.isBlank()) {
            tokenValide = false;
            erreur = "Lien invalide ou manquant.";
            return;
        }

        System.out.println("=== VALIDATION DU TOKEN ===");
        RhInvitationToken t = tokenDAO.findByToken(token);
        if (t == null || !t.isValide()) {
            tokenValide = false;
            erreur = "Ce lien d'activation est expiré ou déjà utilisé. "
                    + "Contactez votre administrateur.";
            return;
        }

        tokenValide = true;
        Utilisateur rh = t.getUtilisateur();
        nomCompletRH = rh.getPrenom() + " " + rh.getNom();

        Entreprise entreprise = rh.getEntreprise();
        if (entreprise != null) {
            nomEntreprise = entreprise.getNom();
        } else {
            nomEntreprise = "";
        }

        System.out.println("=== TOKEN VALIDÉ ===");
        System.out.println("Nom: " + nomCompletRH);
        System.out.println("Entreprise: " + nomEntreprise);
    }

    public String activer() {
        erreur = "";
        succes = "";

        System.out.println("=== MÉTHODE ACTIVER() APPELLÉE ===");
        System.out.println("Token: " + token);
        System.out.println("Mot de passe saisi: " + motDePasse);

        if (motDePasse == null || motDePasse.isBlank()) {
            erreur = "Veuillez saisir un mot de passe.";
            return null;
        }
        if (!motDePasse.equals(confirmMotDePasse)) {
            erreur = "Les mots de passe ne correspondent pas.";
            return null;
        }

        String erreurComplexite = passwordService.messageErreurMotDePasse(motDePasse);
        if (erreurComplexite != null) {
            erreur = erreurComplexite;
            return null;
        }

        try {
            RhInvitationToken t = tokenDAO.findByToken(token);
            if (t == null || !t.isValide()) {
                erreur = "Ce lien a expiré. Contactez votre administrateur.";
                tokenValide = false;
                return null;
            }

            Utilisateur rh = t.getUtilisateur();

            String hashedPassword = passwordService.hasher(motDePasse);
            rh.setPassword(hashedPassword);
            rh.setActif(true);
            utilisateurDAO.update(rh);

            t.setUtilise(true);
            tokenDAO.update(t);

            succes = "Votre compte a été activé avec succès, " + rh.getPrenom() + " !";
            tokenValide = false;  // Fermer le formulaire
            token = "";           // Nettoyer

            System.out.println("=== ACTIVATION RÉUSSIE ===");

        } catch (Exception e) {
            e.printStackTrace();
            erreur = "Une erreur est survenue : " + e.getMessage();
        }

        return null;
    }

    public String allerAuLogin() {
        // Nettoyer complètement le bean
        token = "";
        motDePasse = "";
        confirmMotDePasse = "";
        erreur = "";
        succes = "";
        tokenValide = false;
        nomCompletRH = "";
        nomEntreprise = "";
        return "/login.xhtml?faces-redirect=true";
    }

    // Getters et Setters
    public String getToken() { return token; }
    public void setToken(String t) { this.token = t; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String v) { this.motDePasse = v; }

    public String getConfirmMotDePasse() { return confirmMotDePasse; }
    public void setConfirmMotDePasse(String v) { this.confirmMotDePasse = v; }

    public String getErreur() { return erreur; }
    public String getSucces() { return succes; }
    public boolean isTokenValide() { return tokenValide; }
    public String getNomCompletRH() { return nomCompletRH; }
    public String getNomEntreprise() { return nomEntreprise; }
}