package oi.hamadeni.quikpay.bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.entity.Entreprise;
import oi.hamadeni.quikpay.enums.Role; // IMPORTANT: importer l'enum
import jakarta.ejb.EJB;
import oi.hamadeni.quikpay.dao.UtilisateurDAO;

import java.io.Serializable;

@Named("authBean")
@SessionScoped
public class AuthBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private UtilisateurDAO utilisateurDAO;

    private String email = "";
    private String password = "";
    private String erreur = "";
    private Utilisateur utilisateurConnecte;

    public String login() {
        // Réinitialiser l'erreur
        erreur = "";

        try {
            // Chercher l'utilisateur dans la base de données
            utilisateurConnecte = utilisateurDAO.findByEmail(email);

            if (utilisateurConnecte != null &&
                    utilisateurConnecte.getPassword().equals(password)) {

                // Vérifier que l'utilisateur a une entreprise
                if (utilisateurConnecte.getEntreprise() == null) {
                    erreur = "Votre compte n'est pas associé à une entreprise.";
                    return null;
                }

                // Mettre l'utilisateur en session
                FacesContext facesContext = FacesContext.getCurrentInstance();
                HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(true);
                session.setAttribute("utilisateurConnecte", utilisateurConnecte);

                // Rediriger selon le rôle (comparer avec l'enum)
                Role role = utilisateurConnecte.getRole();

                if (Role.RH == role) {
                    return "/rh/dashboard.xhtml?faces-redirect=true";
                } else if (Role.Admin == role) {
                    return "/admin/dashboard.xhtml?faces-redirect=true";
                } else {
                    return "/employe/dashboard.xhtml?faces-redirect=true";
                }
            } else {
                erreur = "Email ou mot de passe incorrect.";
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            erreur = "Erreur de connexion : " + e.getMessage();
            return null;
        }
    }

    public String logout() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
        if (session != null) {
            session.invalidate();
        }
        utilisateurConnecte = null;
        email = "";
        password = "";
        return "/login.xhtml?faces-redirect=true";
    }

    // Getters et setters
    public String getEmail() { return email; }
    public void setEmail(String e) { this.email = e; }

    public String getPassword() { return password; }
    public void setPassword(String p) { this.password = p; }

    public String getErreur() { return erreur; }

    public Utilisateur getUtilisateurConnecte() { return utilisateurConnecte; }
}