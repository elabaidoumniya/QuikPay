package oi.hamadeni.quikpay.bean;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import oi.hamadeni.quikpay.dao.RegleDAO;
import oi.hamadeni.quikpay.entity.Entreprise;
import oi.hamadeni.quikpay.entity.RegleEntreprise;
import oi.hamadeni.quikpay.entity.Utilisateur;

import java.io.Serializable;

@Named("regleBean")
@SessionScoped
public class RegleBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private RegleDAO regleDAO;

    // Champs formulaire
    private Double  pourcentageSalaireMax;
    private Integer nbRetraitMaxMois;
    private Integer jourClotureMensuelle;
    private Double  plafondMontantRetrait;

    // État UI
    private String  message;
    private boolean messageErreur = false;

    @PostConstruct
    public void init() {
        chargerRegle();
    }

    // ── Récupère l'id de l'entreprise depuis la session (pas le proxy !) ──────
    private Long getEntrepriseId() {
        try {
            FacesContext ctx = FacesContext.getCurrentInstance();
            HttpSession session = (HttpSession) ctx.getExternalContext().getSession(false);
            if (session == null) return null;
            Utilisateur u = (Utilisateur) session.getAttribute("utilisateurConnecte");
            if (u == null || u.getEntreprise() == null) return null;
            // Accéder à l'id UNIQUEMENT - pas besoin de session Hibernate pour ça
            return u.getEntreprise().getId();
        } catch (Exception e) {
            return null;
        }
    }

    private void chargerRegle() {
        try {
            Long entrepriseId = getEntrepriseId();
            if (entrepriseId == null) {
                resetDefaultValues();
                return;
            }
            RegleEntreprise r = regleDAO.findByEntrepriseId(entrepriseId);
            if (r != null) {
                pourcentageSalaireMax = r.getPourcentageSalaireMax();
                nbRetraitMaxMois      = r.getNbRetraitMaxMois();
                jourClotureMensuelle  = r.getJourClotureMensuelle();
                plafondMontantRetrait = r.getPlafondMontantRetrait();
            } else {
                resetDefaultValues();
            }
        } catch (Exception e) {
            e.printStackTrace();
            resetDefaultValues();
        }
    }

    private void resetDefaultValues() {
        pourcentageSalaireMax = 50.0;
        nbRetraitMaxMois      = 3;
        jourClotureMensuelle  = 25;
        plafondMontantRetrait = 5000.0;
    }

    // ── Sauvegarder ──────────────────────────────────────────────────────────
    public String sauvegarder() {
        if (!valider()) return null;

        try {
            Long entrepriseId = getEntrepriseId();
            if (entrepriseId == null) {
                message = "Erreur : compte non associé à une entreprise.";
                messageErreur = true;
                return null;
            }

            RegleEntreprise existante = regleDAO.findByEntrepriseId(entrepriseId);

            if (existante != null) {
                existante.setPourcentageSalaireMax(pourcentageSalaireMax);
                existante.setNbRetraitMaxMois(nbRetraitMaxMois);
                existante.setJourClotureMensuelle(jourClotureMensuelle);
                existante.setPlafondMontantRetrait(plafondMontantRetrait);
                regleDAO.sauvegarder(existante);
                message = "Règles mises à jour avec succès.";
            } else {
                // Charger l'entreprise managée dans le DAO (nouvelle transaction)
                RegleEntreprise nouvelle = new RegleEntreprise(
                        pourcentageSalaireMax,
                        nbRetraitMaxMois,
                        jourClotureMensuelle,
                        plafondMontantRetrait
                );
                regleDAO.sauvegarderAvecEntrepriseId(nouvelle, entrepriseId);
                message = "Règles créées avec succès.";
            }
            messageErreur = false;

        } catch (Exception e) {
            e.printStackTrace();
            message = "Erreur lors de la sauvegarde : " + e.getMessage();
            messageErreur = true;
        }
        return null;
    }

    public String annuler() {
        chargerRegle();
        message = null;
        messageErreur = false;
        return null;
    }

    public String clearMessage() {
        message = null;
        messageErreur = false;
        return null;
    }

    private boolean valider() {
        if (pourcentageSalaireMax == null || pourcentageSalaireMax < 1 || pourcentageSalaireMax > 100) {
            message = "Le pourcentage doit être entre 1 et 100.";
            messageErreur = true;
            return false;
        }
        if (nbRetraitMaxMois == null || nbRetraitMaxMois < 1) {
            message = "Le nombre de retraits par mois doit être au moins 1.";
            messageErreur = true;
            return false;
        }
        if (jourClotureMensuelle == null || jourClotureMensuelle < 1 || jourClotureMensuelle > 28) {
            message = "Le jour de clôture doit être entre 1 et 28.";
            messageErreur = true;
            return false;
        }
        if (plafondMontantRetrait == null || plafondMontantRetrait < 0) {
            message = "Le plafond doit être un montant positif.";
            messageErreur = true;
            return false;
        }
        return true;
    }

    // Getters & Setters
    public Double getPourcentageSalaireMax()          { return pourcentageSalaireMax; }
    public void setPourcentageSalaireMax(Double v)    { this.pourcentageSalaireMax = v; }
    public Integer getNbRetraitMaxMois()              { return nbRetraitMaxMois; }
    public void setNbRetraitMaxMois(Integer v)        { this.nbRetraitMaxMois = v; }
    public Integer getJourClotureMensuelle()          { return jourClotureMensuelle; }
    public void setJourClotureMensuelle(Integer v)    { this.jourClotureMensuelle = v; }
    public Double getPlafondMontantRetrait()          { return plafondMontantRetrait; }
    public void setPlafondMontantRetrait(Double v)    { this.plafondMontantRetrait = v; }
    public String getMessage()                        { return message; }
    public boolean isMessageErreur()                  { return messageErreur; }
}
