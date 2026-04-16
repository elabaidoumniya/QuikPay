package oi.hamadeni.quikpay.bean;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;  // ← CHANGÉ (était SessionScoped)
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import oi.hamadeni.quikpay.dao.CompteBancaireDAO;
import oi.hamadeni.quikpay.dao.UtilisateurDAO;
import oi.hamadeni.quikpay.entity.CompteBancaire;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.enums.Role;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Named("validationCompteBancaireBean")
@RequestScoped  // ← Stateless !
public class ValidationCompteBancaireBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private CompteBancaireDAO compteBancaireDAO;
    @EJB private UtilisateurDAO    utilisateurDAO;  // ← AJOUTÉ

    // ─── Tous les comptes chargés ──────────────────────────────────
    private List<CompteBancaire> tousLesComptes = new ArrayList<>();

    // ─── Comptes filtrés affichés dans le tableau ──────────────────
    private List<CompteBancaire> comptesFiltres = new ArrayList<>();

    // ─── Filtre actif : ATTENTE | VALIDE | REJETE | TOUS ──────────
    private String filtreActif = "TOUS";

    // ─── Feedback message ─────────────────────────────────────────
    private String  message;
    private boolean messageErreur;

    // ─── Stats ────────────────────────────────────────────────────
    private long nbEnAttente;
    private long nbValides;
    private long nbRejetes;
    private long nbTotal;

    // ────────────────────────────────────────────────────────────────
    // RÉCUPÉRATION DU RH CONNECTÉ (vérification rôle)
    // ────────────────────────────────────────────────────────────────
    private boolean isRHConnecte() {
        try {
            HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
                    .getExternalContext().getRequest();
            Object userId = request.getAttribute("jwt_userId");
            if (userId == null) return false;

            Utilisateur u = utilisateurDAO.findById((Long) userId);
            return u != null && Role.RH.equals(u.getRole());
        } catch (Exception e) {
            return false;
        }
    }

    // ────────────────────────────────────────────────────────────────
    // INIT
    // ────────────────────────────────────────────────────────────────
    @PostConstruct
    public void init() {
        if (isRHConnecte()) {
            chargerTout();
        }
    }

    // ────────────────────────────────────────────────────────────────
    // CHARGEMENT
    // ────────────────────────────────────────────────────────────────
    private void chargerTout() {
        tousLesComptes = compteBancaireDAO.findAll();
        calculerStats();
        appliquerFiltre();
    }

    private void calculerStats() {
        nbTotal     = tousLesComptes.size();
        nbEnAttente = tousLesComptes.stream()
                .filter(c -> !c.getEstValide() && !c.getEstRejete())
                .count();
        nbValides   = tousLesComptes.stream()
                .filter(CompteBancaire::getEstValide)
                .count();
        nbRejetes   = tousLesComptes.stream()
                .filter(CompteBancaire::getEstRejete)
                .count();
    }

    private void appliquerFiltre() {
        switch (filtreActif) {
            case "ATTENTE":
                comptesFiltres = tousLesComptes.stream()
                        .filter(c -> !c.getEstValide() && !c.getEstRejete())
                        .collect(Collectors.toList());
                break;
            case "VALIDE":
                comptesFiltres = tousLesComptes.stream()
                        .filter(CompteBancaire::getEstValide)
                        .collect(Collectors.toList());
                break;
            case "REJETE":
                comptesFiltres = tousLesComptes.stream()
                        .filter(CompteBancaire::getEstRejete)
                        .collect(Collectors.toList());
                break;
            default:
                comptesFiltres = new ArrayList<>(tousLesComptes);
        }
    }

    // ────────────────────────────────────────────────────────────────
    // ACTIONS FILTRE
    // ────────────────────────────────────────────────────────────────
    public void filtrerAttente() { filtreActif = "ATTENTE"; chargerTout(); }
    public void filtrerValides()  { filtreActif = "VALIDE";  chargerTout(); }
    public void filtrerRejetes()  { filtreActif = "REJETE";  chargerTout(); }
    public void filtrerTous()     { filtreActif = "TOUS";    chargerTout(); }
    public void rafraichir()      { chargerTout(); clearMessage(); }

    // ────────────────────────────────────────────────────────────────
    // ACTION : VALIDER UN COMPTE
    // ────────────────────────────────────────────────────────────────
    public void valider(Long compteId) {
        if (!isRHConnecte()) return;

        try {
            CompteBancaire compte = compteBancaireDAO.findById(compteId);
            if (compte == null) {
                setErreur("Compte introuvable.");
                return;
            }
            compte.setEstValide(true);
            compte.setEstRejete(false);
            compteBancaireDAO.update(compte);
            setSucces("Compte de " + compte.getTitulaire() + " validé avec succès.");
            chargerTout();
        } catch (Exception e) {
            setErreur("Erreur lors de la validation : " + e.getMessage());
        }
    }

    // ────────────────────────────────────────────────────────────────
    // ACTION : REJETER UN COMPTE
    // ────────────────────────────────────────────────────────────────
    public void rejeter(Long compteId) {
        if (!isRHConnecte()) return;

        try {
            CompteBancaire compte = compteBancaireDAO.findById(compteId);
            if (compte == null) {
                setErreur("Compte introuvable.");
                return;
            }
            compte.setEstValide(false);
            compte.setEstRejete(true);
            compte.setEstPrincipal(false);
            compteBancaireDAO.update(compte);
            setSucces("Compte de " + compte.getTitulaire() + " rejeté.");
            chargerTout();
        } catch (Exception e) {
            setErreur("Erreur lors du rejet : " + e.getMessage());
        }
    }

    // ────────────────────────────────────────────────────────────────
    // ACTION : DÉFINIR COMME PRINCIPAL
    // ────────────────────────────────────────────────────────────────
    public void definirPrincipal(Long compteId) {
        if (!isRHConnecte()) return;

        try {
            CompteBancaire compte = compteBancaireDAO.findById(compteId);
            if (compte == null) {
                setErreur("Compte introuvable.");
                return;
            }
            if (!compte.getEstValide()) {
                setErreur("Un compte non validé ne peut pas être défini comme principal.");
                return;
            }
            compteBancaireDAO.resetComptePrincipal(compte.getEmploye().getId());
            compte.setEstPrincipal(true);
            compteBancaireDAO.update(compte);
            setSucces("Compte principal mis à jour : " + compte.getNomBanque());
            chargerTout();
        } catch (Exception e) {
            setErreur("Erreur : " + e.getMessage());
        }
    }

    // ────────────────────────────────────────────────────────────────
    // ACTION : SUPPRIMER UN COMPTE
    // ────────────────────────────────────────────────────────────────
    public void supprimer(Long compteId) {
        if (!isRHConnecte()) return;

        try {
            CompteBancaire compte = compteBancaireDAO.findByIdEager(compteId);
            if (compte == null) {
                setErreur("Compte introuvable.");
                return;
            }
            String info = compte.getTitulaire() + " — " + compte.getNomBanque();
            compteBancaireDAO.delete(compte);
            setSucces("Compte supprimé : " + info);
            chargerTout();
        } catch (Exception e) {
            setErreur("Erreur lors de la suppression : " + e.getMessage());
        }
    }

    // ────────────────────────────────────────────────────────────────
    // HELPERS MESSAGE
    // ────────────────────────────────────────────────────────────────
    private void setSucces(String msg) { this.message = msg; this.messageErreur = false; }
    private void setErreur(String msg) { this.message = msg; this.messageErreur = true;  }
    public  void clearMessage()        { this.message = null; }

    // ────────────────────────────────────────────────────────────────
    // GETTERS & SETTERS
    // ────────────────────────────────────────────────────────────────
    public List<CompteBancaire> getComptesFiltres()  { return comptesFiltres; }
    public String  getFiltreActif()                  { return filtreActif; }
    public String  getMessage()                      { return message; }
    public boolean isMessageErreur()                 { return messageErreur; }
    public long    getNbEnAttente()                  { return nbEnAttente; }
    public long    getNbValides()                    { return nbValides; }
    public long    getNbRejetes()                    { return nbRejetes; }
    public long    getNbTotal()                      { return nbTotal; }
}