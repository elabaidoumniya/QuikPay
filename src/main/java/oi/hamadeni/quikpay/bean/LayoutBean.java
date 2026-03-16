package oi.hamadeni.quikpay.bean;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import oi.hamadeni.quikpay.entity.Employe;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.enums.Role;

import java.io.Serializable;

@Named("layoutBean")
@SessionScoped
public class LayoutBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private Employe employe;

    @PostConstruct
    public void init() {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSession(false);

        if (session == null) return;

        Utilisateur utilisateur = (Utilisateur) session
                .getAttribute("utilisateurConnecte");

        if (utilisateur == null) return;
        if (!Role.Employe.equals(utilisateur.getRole())) return;

        employe = (Employe) utilisateur;
    }

    public String getNomComplet() {
        if (employe == null) return "";
        return employe.getPrenom() + " " + employe.getNom();
    }

    // ─── Initiales pour l'avatar ──────────────────────────────────
    public String getInitiales() {
        if (employe == null) return "?";
        return String.valueOf(employe.getPrenom().charAt(0)).toUpperCase()
                + String.valueOf(employe.getNom().charAt(0)).toUpperCase();
    }
}