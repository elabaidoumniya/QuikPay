package oi.hamadeni.quikpay.bean;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import oi.hamadeni.quikpay.dao.ContratDAO;
import oi.hamadeni.quikpay.dao.EmployeDAO;
import oi.hamadeni.quikpay.entity.Contrat;
import oi.hamadeni.quikpay.entity.Employe;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.enums.Role;

import java.io.Serializable;

@Named("profilBean")
@RequestScoped
public class ProfilBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private AuthBean authBean;

    @EJB
    private EmployeDAO employeDAO;

    @EJB
    private ContratDAO contratDAO;

    // ─── Données ──────────────────────────────────────────────
    private Employe employe;
    private Contrat contrat;

    // ─── Mode édition ─────────────────────────────────────────
    private boolean modeEdition = false;

    // ─── Champs éditables (copie pour ne pas modifier direct) ─
    private String editNom;
    private String editPrenom;
    private String editEmail;
    private String editTelephone;

    // ────────────────────────────────────────────────────────────
    // INIT
    // ────────────────────────────────────────────────────────────
    @PostConstruct
    public void init() {
//        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
//                .getExternalContext().getSession(false);
//
//        if (session == null) return;

        Utilisateur utilisateur = authBean.getUtilisateurConnecte();

        if (utilisateur == null) return;
        if (!Role.Employe.equals(utilisateur.getRole())) return;

        employe = (Employe) utilisateur;

        // ── Charger le contrat ────────────────────────────────
        contrat = contratDAO.findByEmployeId(employe.getId());

        // ── Initialiser les champs éditables ──────────────────
        initialiserChamps();
    }

    // ────────────────────────────────────────────────────────────
    // INITIALISER LES CHAMPS ÉDITABLES
    // ────────────────────────────────────────────────────────────
    private void initialiserChamps() {
        editNom       = employe.getNom();
        editPrenom    = employe.getPrenom();
        editEmail     = employe.getEmail();
        editTelephone = employe.getTelephone();
    }

    // ────────────────────────────────────────────────────────────
    // ACTION : TOGGLE MODE ÉDITION
    // ────────────────────────────────────────────────────────────
    public void toggleEdition() {
        modeEdition = !modeEdition;
        // Si on annule → réinitialiser les champs
        if (!modeEdition) initialiserChamps();
    }

    // ────────────────────────────────────────────────────────────
    // ACTION : SAUVEGARDER
    // ────────────────────────────────────────────────────────────
    public void sauvegarder() {
        FacesContext fc = FacesContext.getCurrentInstance();

        // ── Appliquer les modifications ───────────────────────
        employe.setNom(editNom);
        employe.setPrenom(editPrenom);
        employe.setEmail(editEmail);
        employe.setTelephone(editTelephone);

        employeDAO.update(employe);

        // ── Mettre à jour la session ──────────────────────────
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                .getExternalContext().getSession(false);
        if (session != null) {
            session.setAttribute("utilisateurConnecte", employe);
        }

        modeEdition = false;

        fc.addMessage(null, new FacesMessage(
                FacesMessage.SEVERITY_INFO,
                "✅ Succès",
                "Vos informations ont été mises à jour avec succès."));
    }

    // ────────────────────────────────────────────────────────────
    // HELPERS AFFICHAGE
    // ────────────────────────────────────────────────────────────
    public String getInitiales() {
        if (employe == null) return "?";
        return String.valueOf(employe.getPrenom().charAt(0)).toUpperCase()
                + String.valueOf(employe.getNom().charAt(0)).toUpperCase();
    }

    public String getNomComplet() {
        if (employe == null) return "";
        return employe.getPrenom() + " " + employe.getNom();
    }

    public String getMatricule() {
        if (employe == null) return "";
        // Matricule = EMP + ID paddé sur 5 chiffres ex: EMP00042
        return String.format("EMP%05d", employe.getId());
    }

    // ────────────────────────────────────────────────────────────
    // GETTERS & SETTERS
    // ────────────────────────────────────────────────────────────
    public Employe getEmploye()                    { return employe; }
    public Contrat getContrat()                    { return contrat; }
    public boolean isModeEdition()                 { return modeEdition; }

    public String getEditNom()                     { return editNom; }
    public void setEditNom(String v)               { this.editNom = v; }

    public String getEditPrenom()                  { return editPrenom; }
    public void setEditPrenom(String v)            { this.editPrenom = v; }

    public String getEditEmail()                   { return editEmail; }
    public void setEditEmail(String v)             { this.editEmail = v; }

    public String getEditTelephone()               { return editTelephone; }
    public void setEditTelephone(String v)         { this.editTelephone = v; }
}