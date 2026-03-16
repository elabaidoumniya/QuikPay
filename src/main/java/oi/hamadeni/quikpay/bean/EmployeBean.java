package oi.hamadeni.quikpay.bean;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import oi.hamadeni.quikpay.dao.EmployeDAO;
import oi.hamadeni.quikpay.entity.Contrat;
import oi.hamadeni.quikpay.entity.Employe;
import oi.hamadeni.quikpay.enums.Role;
import oi.hamadeni.quikpay.enums.StatutContrat;

import jakarta.faces.model.SelectItem;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Named("employeBean")
@SessionScoped
public class EmployeBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @EJB
    private EmployeDAO employeDAO;

    // Champs employé
    private String email;
    private String password;
    private String nom;
    private String prenom;
    private String telephone;
    private String cin;
    private String adresse;
    private String dateNaissance;
    private String dateEmbauche;

    // Champs contrat
    private String typeContrat;
    private String poste;
    private Double salaireNet;
    private String dateDebutContrat;
    private String dateFinContrat;
    private StatutContrat statutContrat = StatutContrat.ACTIF;

    // État du formulaire
    private Long selectedId;
    private String message;
    private boolean messageErreur = false;
    private boolean modeEdition = false;
    private boolean showForm    = false;
  // Fiche détail
    private Employe employeSelectionne = null;
    private boolean showDetail         = false;

    // ── Liste des employés ─────────────────────────────────────────────────────
    public List<Employe> getEmployes() {
        return employeDAO.findAll();
    }

    // ── Ouvrir le formulaire "Nouvel employé" ──────────────────────────────────
    public String nouveauFormulaire() {
        resetFormulaire();
        modeEdition = false;
        showForm    = true;   // ← afficher le formulaire
        return null;
    }

    // ── Annuler / fermer le formulaire ─────────────────────────────────────────
    public String annuler() {
        resetFormulaire();
        showForm    = false;
        modeEdition = false;
        message     = null;
        return null;
    }

    // ── Sauvegarder (création ou modification) ─────────────────────────────────
    public String sauvegarder() {
        try {
            if (modeEdition) {
                // --- Modification ---
                Employe e = employeDAO.findById(selectedId);
                e.setNom(nom);
                e.setPrenom(prenom);
                e.setEmail(email);
                e.setTelephone(telephone);
                e.setCin(cin);
                e.setAdresse(adresse);
                e.setDateNaissance(LocalDate.parse(dateNaissance, FMT));
                e.setDateEmbauche(LocalDate.parse(dateEmbauche, FMT));
                if (e.getContrat() != null) {
                    e.getContrat().setTypeContrat(typeContrat);
                    e.getContrat().setPoste(poste);
                    e.getContrat().setSalaireNet(salaireNet);
                    e.getContrat().setDateDebut(LocalDate.parse(dateDebutContrat, FMT));
                    e.getContrat().setDateFin(
                            dateFinContrat != null && !dateFinContrat.isEmpty()
                                    ? LocalDate.parse(dateFinContrat, FMT) : null);
                    e.getContrat().setStatut(statutContrat);
                }
                employeDAO.update(e);
                message = "Employé modifié avec succès.";
                messageErreur = false;
            } else {
                // --- Création ---
                Employe e = new Employe(
                        email, password, nom, prenom, Role.Employe,
                        cin,
                        LocalDate.parse(dateNaissance, FMT),
                        adresse,
                        LocalDate.parse(dateEmbauche, FMT)
                );
                e.setTelephone(telephone);
                Contrat c = new Contrat(
                        typeContrat,
                        statutContrat,
                        dateFinContrat != null && !dateFinContrat.isEmpty()
                                ? LocalDate.parse(dateFinContrat, FMT) : null,
                        LocalDate.parse(dateDebutContrat, FMT),
                        salaireNet,
                        poste,
                        e
                );
                e.setContrat(c);
                employeDAO.save(e);
                message = "Employé ajouté avec succès.";
                messageErreur = false;
            }
            showForm    = false;   // fermer le formulaire après succès
            modeEdition = false;
            resetFormulaire();
        } catch (Exception ex) {
            message = "Erreur : " + ex.getMessage();
            messageErreur = true;
        }
        return null;
    }

    // ── Charger l'employé dans le formulaire (bouton Modifier) ─────────────────
    public String editer(Long id) {
        Employe e = employeDAO.findById(id);
        if (e == null) {
            message = "Employé introuvable.";
            return null;
        }
        selectedId    = e.getId();
        nom           = e.getNom();
        prenom        = e.getPrenom();
        email         = e.getEmail();
        telephone     = e.getTelephone();
        cin           = e.getCin();
        adresse       = e.getAdresse();
        dateNaissance = e.getDateNaissance() != null ? e.getDateNaissance().format(FMT) : "";
        dateEmbauche  = e.getDateEmbauche()  != null ? e.getDateEmbauche().format(FMT)  : "";
        if (e.getContrat() != null) {
            typeContrat      = e.getContrat().getTypeContrat();
            poste            = e.getContrat().getPoste();
            salaireNet       = e.getContrat().getSalaireNet();
            dateDebutContrat = e.getContrat().getDateDebut() != null
                    ? e.getContrat().getDateDebut().format(FMT) : "";
            dateFinContrat   = e.getContrat().getDateFin() != null
                    ? e.getContrat().getDateFin().format(FMT) : "";
            statutContrat    = e.getContrat().getStatut();
        }
        modeEdition = true;
        showForm    = true;   // ← afficher le formulaire
        message     = null;
        return null;
    }

    // ── Suspendre le contrat ───────────────────────────────────────────────────
    public String suspendre(Long id) {
        Employe e = employeDAO.findById(id);
        if (e != null && e.getContrat() != null) {
            e.getContrat().setStatut(StatutContrat.SUSPENDU);
            employeDAO.update(e);
            message = "Contrat de " + e.getPrenom() + " " + e.getNom() + " suspendu.";
            messageErreur = false;
        }
        return null;
    }

    // ── Voir la fiche détail ────────────────────────────────────────────────
    public String voir(Long id) {
        employeSelectionne = employeDAO.findById(id);
        showDetail = true;
        showForm   = false;
        return null;
    }

    public String fermerDetail() {
        employeSelectionne = null;
        showDetail = false;
        return null;
    }

    // ── Supprimer ─────────────────────────────────────────────────────────────
    public String supprimer(Long id) {
        employeDAO.delete(id);
        message = "Employé supprimé avec succès.";
        messageErreur = false;
        return null;
    }

    // ── SelectItems pour le statut contrat ────────────────────────────────────
    public List<SelectItem> getStatutsContrat() {
        return Arrays.stream(StatutContrat.values())
                .map(s -> new SelectItem(s, s.name()))
                .collect(Collectors.toList());
    }

    // ── Reset interne ─────────────────────────────────────────────────────────
    private void resetFormulaire() {
        email = ""; password = ""; nom = ""; prenom = "";
        telephone = ""; cin = ""; adresse = "";
        dateNaissance = ""; dateEmbauche = "";
        typeContrat = ""; poste = ""; salaireNet = null;
        dateDebutContrat = ""; dateFinContrat = "";
        statutContrat = StatutContrat.ACTIF;
        selectedId = null;
    }

    // ── Effacer le message (appelé par auto-dismiss JS) ──────────────────────
    public String clearMessage() {
        message = null;
        messageErreur = false;
        return null;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────
    public String getEmail()                      { return email; }
    public void setEmail(String v)                { this.email = v; }
    public String getPassword()                   { return password; }
    public void setPassword(String v)             { this.password = v; }
    public String getNom()                        { return nom; }
    public void setNom(String v)                  { this.nom = v; }
    public String getPrenom()                     { return prenom; }
    public void setPrenom(String v)               { this.prenom = v; }
    public String getTelephone()                  { return telephone; }
    public void setTelephone(String v)            { this.telephone = v; }
    public String getCin()                        { return cin; }
    public void setCin(String v)                  { this.cin = v; }
    public String getAdresse()                    { return adresse; }
    public void setAdresse(String v)              { this.adresse = v; }
    public String getDateNaissance()              { return dateNaissance; }
    public void setDateNaissance(String v)        { this.dateNaissance = v; }
    public String getDateEmbauche()               { return dateEmbauche; }
    public void setDateEmbauche(String v)         { this.dateEmbauche = v; }
    public String getTypeContrat()                { return typeContrat; }
    public void setTypeContrat(String v)          { this.typeContrat = v; }
    public String getPoste()                      { return poste; }
    public void setPoste(String v)                { this.poste = v; }
    public Double getSalaireNet()                 { return salaireNet; }
    public void setSalaireNet(Double v)           { this.salaireNet = v; }
    public String getDateDebutContrat()           { return dateDebutContrat; }
    public void setDateDebutContrat(String v)     { this.dateDebutContrat = v; }
    public String getDateFinContrat()             { return dateFinContrat; }
    public void setDateFinContrat(String v)       { this.dateFinContrat = v; }
    public StatutContrat getStatutContrat()       { return statutContrat; }
    public void setStatutContrat(StatutContrat v) { this.statutContrat = v; }
    public String getMessage()                    { return message; }
    public boolean isModeEdition()                { return modeEdition; }
    public boolean isShowForm()                   { return showForm; }
    public Employe getEmployeSelectionne()        { return employeSelectionne; }
    public boolean isShowDetail()                 { return showDetail; }
    public boolean isMessageErreur()              { return messageErreur; }
}
