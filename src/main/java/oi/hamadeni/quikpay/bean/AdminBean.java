package oi.hamadeni.quikpay.bean;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import oi.hamadeni.quikpay.dao.EntrepriseDAO;
import oi.hamadeni.quikpay.dao.TransactionDAO;
import oi.hamadeni.quikpay.entity.Entreprise;

import java.io.Serializable;
import java.util.List;

@Named("adminBean")
@SessionScoped
public class AdminBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private EntrepriseDAO  entrepriseDAO;
    @EJB private TransactionDAO transactionDAO;

    // ── Champs formulaire entreprise ──────────────────────────────
    private String nom;
    private String siret;
    private String siren;
    private String email;
    private String telephone;
    private String adresse;
    private String secteurActivite;
    private Integer maxEmployes;        // quota max employés

    // ── Stats dashboard ───────────────────────────────────────────
    private Long   nbEntreprises    = 0L;
    private Long   nbEmployes       = 0L;
    private Long   nbTransactionsMois = 0L;
    private Double volumeMois       = 0.0;
    private Double volumeTotal      = 0.0;
    private Double tauxSucces       = 0.0;
    private List<Object[]> topEntreprises;

    // ── État UI ───────────────────────────────────────────────────
    private Long       selectedId;
    private String     message;
    private boolean    messageErreur        = false;
    private boolean    showForm             = false;
    private boolean    modeEdition          = false;
    private Entreprise entrepriseSelectionnee = null;
    private boolean    showDetail           = false;

    // ─────────────────────────────────────────────────────────────
    // INIT
    // ─────────────────────────────────────────────────────────────
    @PostConstruct
    public void init() {
        chargerStats();
    }

    public void chargerStats() {
        try {
            nbEntreprises      = entrepriseDAO.countAll();
            nbEmployes         = entrepriseDAO.countEmployes();
            nbTransactionsMois = transactionDAO.countMoisCourant();
            volumeMois         = transactionDAO.volumeMoisCourant();
            volumeTotal        = transactionDAO.volumeTotal();
            tauxSucces         = transactionDAO.tauxSucces();
            topEntreprises     = transactionDAO.topEntreprises();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void rafraichir() { chargerStats(); }

    // ─────────────────────────────────────────────────────────────
    // LISTE & STATS
    // ─────────────────────────────────────────────────────────────
    public List<Entreprise> getEntreprises() {
        return entrepriseDAO.findAll();
    }

    public long getNbUtilisateurs(Long entrepriseId) {
        return entrepriseDAO.countUtilisateursByEntrepriseId(entrepriseId);
    }

    // ─────────────────────────────────────────────────────────────
    // CRUD ENTREPRISE
    // ─────────────────────────────────────────────────────────────
    public String nouvelleEntreprise() {
        resetFormulaire();
        modeEdition = false;
        showForm    = true;
        showDetail  = false;
        return null;
    }

    public String annuler() {
        resetFormulaire();
        showForm = false;
        message  = null;
        return null;
    }

    public String sauvegarder() {
        if (!valider()) return null;
        try {
            if (modeEdition) {
                Entreprise e = entrepriseDAO.findById(selectedId);
                e.setNom(nom);
                e.setSiret(siret);
                e.setSiren(siren);
                e.setEmail(email);
                e.setTelephone(telephone);
                e.setAdresse(adresse);
                e.setSecteurActivite(secteurActivite);
                entrepriseDAO.update(e);
                message = "Entreprise modifiée avec succès.";
            } else {
                if (entrepriseDAO.existsBySiret(siret, null)) {
                    message = "Ce numéro SIRET est déjà enregistré.";
                    messageErreur = true;
                    return null;
                }
                if (entrepriseDAO.existsByEmail(email, null)) {
                    message = "Cet email est déjà utilisé.";
                    messageErreur = true;
                    return null;
                }
                Entreprise e = new Entreprise(nom, siret, siren, email,
                        telephone, adresse, null, secteurActivite);
                entrepriseDAO.save(e);
                message = "Entreprise créée avec succès.";
            }
            messageErreur = false;
            showForm      = false;
            modeEdition   = false;
            resetFormulaire();
            chargerStats();
        } catch (Exception ex) {
            message = "Erreur : " + ex.getMessage();
            messageErreur = true;
        }
        return null;
    }

    public String editer(Long id) {
        Entreprise e = entrepriseDAO.findById(id);
        if (e == null) { message = "Entreprise introuvable."; return null; }
        selectedId      = e.getId();
        nom             = e.getNom();
        siret           = e.getSiret();
        siren           = e.getSiren();
        email           = e.getEmail();
        telephone       = e.getTelephone();
        adresse         = e.getAdresse();
        secteurActivite = e.getSecteurActivite();
        modeEdition     = true;
        showForm        = true;
        showDetail      = false;
        message         = null;
        return null;
    }

    public String voir(Long id) {
        entrepriseSelectionnee = entrepriseDAO.findById(id);
        showDetail = true;
        showForm   = false;
        return null;
    }

    public String fermerDetail() {
        entrepriseSelectionnee = null;
        showDetail = false;
        return null;
    }

    // ─────────────────────────────────────────────────────────────
    // SUPPRESSION
    // ─────────────────────────────────────────────────────────────
    public String supprimer(Long id) {
        try {
            entrepriseDAO.delete(id);
            message = "Entreprise supprimée avec succès.";
            messageErreur = false;
            if (entrepriseSelectionnee != null &&
                    entrepriseSelectionnee.getId().equals(id)) {
                entrepriseSelectionnee = null;
                showDetail = false;
            }
            chargerStats();
        } catch (Exception ex) {
            message = "Erreur suppression : " + ex.getMessage();
            messageErreur = true;
        }
        return null;
    }

    // ─────────────────────────────────────────────────────────────
    // AUTO-DISMISS
    // ─────────────────────────────────────────────────────────────
    public String clearMessage() {
        message = null;
        messageErreur = false;
        return null;
    }

    // ─────────────────────────────────────────────────────────────
    // VALIDATION
    // ─────────────────────────────────────────────────────────────
    private boolean valider() {
        if (nom == null || nom.trim().isEmpty()) {
            message = "Le nom de l'entreprise est obligatoire.";
            messageErreur = true; return false;
        }
        if (siret == null || siret.trim().isEmpty()) {
            message = "Le numéro SIRET est obligatoire.";
            messageErreur = true; return false;
        }
        if (email == null || email.trim().isEmpty()) {
            message = "L'email est obligatoire.";
            messageErreur = true; return false;
        }
        return true;
    }

    private void resetFormulaire() {
        nom = ""; siret = ""; siren = ""; email = "";
        telephone = ""; adresse = ""; secteurActivite = "";
        maxEmployes = null;
        selectedId = null;
    }

    // ─────────────────────────────────────────────────────────────
    // GETTERS & SETTERS
    // ─────────────────────────────────────────────────────────────
    public String getNom()                             { return nom; }
    public void setNom(String v)                       { this.nom = v; }
    public String getSiret()                           { return siret; }
    public void setSiret(String v)                     { this.siret = v; }
    public String getSiren()                           { return siren; }
    public void setSiren(String v)                     { this.siren = v; }
    public String getEmail()                           { return email; }
    public void setEmail(String v)                     { this.email = v; }
    public String getTelephone()                       { return telephone; }
    public void setTelephone(String v)                 { this.telephone = v; }
    public String getAdresse()                         { return adresse; }
    public void setAdresse(String v)                   { this.adresse = v; }
    public String getSecteurActivite()                 { return secteurActivite; }
    public void setSecteurActivite(String v)           { this.secteurActivite = v; }
    public Integer getMaxEmployes()                    { return maxEmployes; }
    public void setMaxEmployes(Integer v)              { this.maxEmployes = v; }

    public String  getMessage()                        { return message; }
    public boolean isMessageErreur()                   { return messageErreur; }
    public boolean isShowForm()                        { return showForm; }
    public boolean isModeEdition()                     { return modeEdition; }
    public Entreprise getEntrepriseSelectionnee()      { return entrepriseSelectionnee; }
    public boolean isShowDetail()                      { return showDetail; }

    // Stats
    public Long   getNbEntreprises()                   { return nbEntreprises; }
    public Long   getNbEmployes()                      { return nbEmployes; }
    public Long   getNbTransactionsMois()              { return nbTransactionsMois; }
    public Double getVolumeMois()                      { return volumeMois; }
    public Double getVolumeTotal()                     { return volumeTotal; }
    public Double getTauxSucces()                      { return tauxSucces; }
    public List<Object[]> getTopEntreprises()          { return topEntreprises; }
}