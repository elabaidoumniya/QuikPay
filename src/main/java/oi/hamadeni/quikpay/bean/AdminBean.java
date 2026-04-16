package oi.hamadeni.quikpay.bean;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import oi.hamadeni.quikpay.dao.EntrepriseDAO;
import oi.hamadeni.quikpay.dao.TransactionDAO;
import oi.hamadeni.quikpay.dao.UtilisateurDAO;
import oi.hamadeni.quikpay.entity.Entreprise;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.service.EntrepriseService;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Named("adminBean")
@RequestScoped
public class AdminBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private EntrepriseDAO     entrepriseDAO;
    @EJB private TransactionDAO    transactionDAO;
    @EJB private UtilisateurDAO    utilisateurDAO;
    @EJB private EntrepriseService entrepriseService;

    // ── Champs formulaire entreprise ──────────────────────────────
    private String nom;
    private String siret;
    private String siren;
    private String telephone;
    private String adresse;
    private String secteurActivite;

    // ── Champs RH ─────────────────────────────────────────────────
    private String rhPrenom;
    private String rhNom;
    private String rhEmail;
    private String rhEmailActuel;

    // ── Stats dashboard ───────────────────────────────────────────
    private Long           nbEntreprises      = 0L;
    private Long           nbEmployes         = 0L;
    private Long           nbTransactionsMois = 0L;
    private Double         volumeMois         = 0.0;
    private Double         volumeTotal        = 0.0;
    private Double         tauxSucces         = 0.0;
    private List<Object[]> topEntreprises;

    // ── Cache liste entreprises + RH (évite N+1 et boucle infinie) ──
    private List<Entreprise>       entreprisesCache = null;
    private Map<Long, Utilisateur> cacheRH          = new HashMap<>();

    // ── État UI ───────────────────────────────────────────────────
    private Long       selectedId;
    private String     message;
    private boolean    messageErreur          = false;
    private boolean    showForm               = false;
    private boolean    modeEdition            = false;
    private Entreprise entrepriseSelectionnee = null;
    private boolean    showDetail             = false;

    // ─────────────────────────────────────────────────────────────
    // INIT
    // ─────────────────────────────────────────────────────────────
    @PostConstruct
    public void init() {
        chargerStats();
    }

    // ─────────────────────────────────────────────────────────────
    // CACHE
    // ─────────────────────────────────────────────────────────────
    private void invalidateCache() {
        entreprisesCache = null;
        cacheRH.clear();
        lignesCache = null;  // ← ajouter
    }

    // ─────────────────────────────────────────────────────────────
    // STATS
    // ─────────────────────────────────────────────────────────────
    public void chargerStats() {
        invalidateCache();   // ← vide le cache avant chaque rechargement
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
    // LISTE & HELPERS
    // ─────────────────────────────────────────────────────────────
    private List<EntrepriseRhDTO> lignesCache = null;

    public List<EntrepriseRhDTO> getLignes() {
        if (lignesCache == null) {
            lignesCache = new java.util.ArrayList<>();
            for (Entreprise e : entrepriseDAO.findAll()) {
                Utilisateur rh = utilisateurDAO.findRhByEntrepriseId(e.getId());
                long nb = entrepriseDAO.countUtilisateursByEntrepriseId(e.getId());
                lignesCache.add(new EntrepriseRhDTO(e, rh, nb));
            }
        }
        return lignesCache;
    }
    public List<EntrepriseRhDTO> getEntreprises() {
        return getLignes();
    }
    public long getNbUtilisateurs(Long entrepriseId) {
        return entrepriseDAO.countUtilisateursByEntrepriseId(entrepriseId);
    }

    /** Retourne le RH depuis le cache — évite N+1 requêtes dans le tableau. */
    public Utilisateur getRhDeEntreprise(Long entrepriseId) {
        return cacheRH.computeIfAbsent(entrepriseId,
                id -> utilisateurDAO.findRhByEntrepriseId(id));
    }

    /** Utilisé dans la fiche détail. */
    public Utilisateur getRhDeLEntrepriseSelectionnee() {
        if (entrepriseSelectionnee == null) return null;
        return getRhDeEntreprise(entrepriseSelectionnee.getId());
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
                // ── Modification ──────────────────────────────────
                Entreprise e = entrepriseDAO.findById(selectedId);
                e.setNom(nom);
                e.setSiret(siret);
                e.setSiren(siren);
                e.setTelephone(telephone);
                e.setAdresse(adresse);
                e.setSecteurActivite(secteurActivite);
                entrepriseDAO.update(e);

                boolean emailRhChange = rhEmailActuel != null
                        && !rhEmailActuel.equalsIgnoreCase(rhEmail);

                if (emailRhChange) {
                    entrepriseService.remplacerRH(selectedId, rhPrenom, rhNom, rhEmail);
                    message = "Entreprise modifiée. Nouvelle invitation envoyée au RH.";
                } else {
                    Utilisateur rh = utilisateurDAO.findRhByEntrepriseId(selectedId);
                    if (rh != null) {
                        rh.setPrenom(rhPrenom);
                        rh.setNom(rhNom);
                        utilisateurDAO.update(rh);
                    }
                    message = "Entreprise modifiée avec succès.";
                }

            } else {
                // ── Création ──────────────────────────────────────
                if (entrepriseDAO.existsBySiret(siret, null)) {
                    message = "Ce numéro SIRET est déjà enregistré.";
                    messageErreur = true;
                    return null;
                }
                if (utilisateurDAO.findByEmail(rhEmail) != null) {
                    message = "Cet email RH est déjà utilisé par un autre compte.";
                    messageErreur = true;
                    return null;
                }

                entrepriseService.creerAvecRH(
                        nom, siret, siren, telephone, adresse, secteurActivite,
                        rhPrenom, rhNom, rhEmail);

                message = "Entreprise créée. Invitation envoyée à " + rhEmail + ".";
            }

            messageErreur = false;
            showForm      = false;
            modeEdition   = false;
            resetFormulaire();
            invalidateCache();   // ← vide le cache AVANT chargerStats
            chargerStats();

        } catch (Exception ex) {
            ex.printStackTrace();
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
        telephone       = e.getTelephone();
        adresse         = e.getAdresse();
        secteurActivite = e.getSecteurActivite();

        Utilisateur rh = utilisateurDAO.findRhByEntrepriseId(id);
        if (rh != null) {
            rhPrenom      = rh.getPrenom();
            rhNom         = rh.getNom();
            rhEmail       = rh.getEmail();
            rhEmailActuel = rh.getEmail();
        } else {
            rhPrenom = rhNom = rhEmail = rhEmailActuel = "";
        }

        modeEdition = true;
        showForm    = true;
        showDetail  = false;
        message     = null;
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
            if (entrepriseSelectionnee != null
                    && entrepriseSelectionnee.getId().equals(id)) {
                entrepriseSelectionnee = null;
                showDetail = false;
            }
            invalidateCache();   // ← vide le cache AVANT chargerStats
            chargerStats();
        } catch (Exception ex) {
            message = "Erreur suppression : " + ex.getMessage();
            messageErreur = true;
        }
        return null;
    }

    // ─────────────────────────────────────────────────────────────
    // RÉINVITATION RH
    // ─────────────────────────────────────────────────────────────
    public String renvoyerInvitation(Long entrepriseId) {
        try {
            entrepriseService.renvoyerInvitationRH(entrepriseId);
            message = "Invitation renvoyée avec succès.";
            messageErreur = false;
            if (entrepriseSelectionnee != null
                    && entrepriseSelectionnee.getId().equals(entrepriseId)) {
                entrepriseSelectionnee = entrepriseDAO.findById(entrepriseId);
            }
            cacheRH.remove(entrepriseId);  // invalider uniquement ce RH
        } catch (Exception ex) {
            message = "Erreur : " + ex.getMessage();
            messageErreur = true;
        }
        return null;
    }

    // ─────────────────────────────────────────────────────────────
    // AUTO-DISMISS MESSAGE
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
        if (rhPrenom == null || rhPrenom.trim().isEmpty()) {
            message = "Le prénom du responsable RH est obligatoire.";
            messageErreur = true; return false;
        }
        if (rhNom == null || rhNom.trim().isEmpty()) {
            message = "Le nom du responsable RH est obligatoire.";
            messageErreur = true; return false;
        }
        if (rhEmail == null || rhEmail.trim().isEmpty()) {
            message = "L'email du responsable RH est obligatoire.";
            messageErreur = true; return false;
        }
        if (!rhEmail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            message = "L'adresse email du RH n'est pas valide.";
            messageErreur = true; return false;
        }
        return true;
    }

    private void resetFormulaire() {
        nom = ""; siret = ""; siren = "";
        telephone = ""; adresse = ""; secteurActivite = "";
        rhPrenom = ""; rhNom = ""; rhEmail = ""; rhEmailActuel = "";
        selectedId = null;
    }
    public static class EntrepriseRhDTO implements Serializable {
        private final Entreprise entreprise;
        private final Utilisateur rh;
        private final long nbUtilisateurs;

        public EntrepriseRhDTO(Entreprise e, Utilisateur rh, long nb) {
            this.entreprise = e;
            this.rh = rh;
            this.nbUtilisateurs = nb;
        }

        // Getters pour JSF/EL
        public Entreprise getEntreprise() {
            return entreprise;
        }

        public Utilisateur getRh() {
            return rh;
        }

        public long getNbUtilisateurs() {
            return nbUtilisateurs;
        }

        // Méthodes de délégation pour accéder directement aux propriétés de l'entreprise
        public String getNom() {
            return entreprise != null ? entreprise.getNom() : null;
        }

        public String getSiret() {
            return entreprise != null ? entreprise.getSiret() : null;
        }

        public String getSiren() {
            return entreprise != null ? entreprise.getSiren() : null;
        }

        public String getTelephone() {
            return entreprise != null ? entreprise.getTelephone() : null;
        }

        public String getAdresse() {
            return entreprise != null ? entreprise.getAdresse() : null;
        }

        public String getSecteurActivite() {
            return entreprise != null ? entreprise.getSecteurActivite() : null;
        }

        public Long getId() {
            return entreprise != null ? entreprise.getId() : null;
        }
    }
    // ─────────────────────────────────────────────────────────────
    // GETTERS & SETTERS
    // ─────────────────────────────────────────────────────────────
    public String getNom()                              { return nom; }
    public void   setNom(String v)                      { this.nom = v; }
    public String getSiret()                            { return siret; }
    public void   setSiret(String v)                    { this.siret = v; }
    public String getSiren()                            { return siren; }
    public void   setSiren(String v)                    { this.siren = v; }
    public String getTelephone()                        { return telephone; }
    public void   setTelephone(String v)                { this.telephone = v; }
    public String getAdresse()                          { return adresse; }
    public void   setAdresse(String v)                  { this.adresse = v; }
    public String getSecteurActivite()                  { return secteurActivite; }
    public void   setSecteurActivite(String v)          { this.secteurActivite = v; }

    public String getRhPrenom()                         { return rhPrenom; }
    public void   setRhPrenom(String v)                 { this.rhPrenom = v; }
    public String getRhNom()                            { return rhNom; }
    public void   setRhNom(String v)                    { this.rhNom = v; }
    public String getRhEmail()                          { return rhEmail; }
    public void   setRhEmail(String v)                  { this.rhEmail = v; }
    public String getRhEmailActuel()                    { return rhEmailActuel; }

    public String  getMessage()                         { return message; }
    public boolean isMessageErreur()                    { return messageErreur; }
    public boolean isShowForm()                         { return showForm; }
    public boolean isModeEdition()                      { return modeEdition; }
    public Entreprise getEntrepriseSelectionnee()       { return entrepriseSelectionnee; }
    public boolean isShowDetail()                       { return showDetail; }

    // Stats
    public Long            getNbEntreprises()           { return nbEntreprises; }
    public Long            getNbEmployes()              { return nbEmployes; }
    public Long            getNbTransactionsMois()      { return nbTransactionsMois; }
    public Double          getVolumeMois()              { return volumeMois; }
    public Double          getVolumeTotal()             { return volumeTotal; }
    public Double          getTauxSucces()              { return tauxSucces; }
    public List<Object[]>  getTopEntreprises()          { return topEntreprises; }
}