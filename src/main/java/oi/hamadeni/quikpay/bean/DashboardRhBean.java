package oi.hamadeni.quikpay.bean;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import oi.hamadeni.quikpay.dao.CompteBancaireDAO;
import oi.hamadeni.quikpay.dao.ContratDAO;
import oi.hamadeni.quikpay.dao.EmployeDAO;
import oi.hamadeni.quikpay.entity.Employe;
import oi.hamadeni.quikpay.entity.Entreprise;
import oi.hamadeni.quikpay.entity.Utilisateur;

import java.io.Serializable;
import java.util.List;

@Named("dashboardRhBean")
@SessionScoped
public class DashboardRhBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB private EmployeDAO        employeDAO;
    @EJB private ContratDAO        contratDAO;
    @EJB private CompteBancaireDAO compteBancaireDAO;

    // ─── Stats ────────────────────────────────────────────────────
    private Long employesActifs      = 0L;
    private Long contratsActifs      = 0L;
    private Long contratsSuspendus   = 0L;
    private Long demandesEnAttente   = 0L;   // comptes bancaires en attente de validation

    // ─── Table derniers employés ──────────────────────────────────
    private List<Employe> derniersEmployes;

    // ────────────────────────────────────────────────────────────────
    // INIT
    // ────────────────────────────────────────────────────────────────
    @PostConstruct
    public void init() {
        chargerDonnees();
    }

    // ────────────────────────────────────────────────────────────────
    // SESSION
    // ────────────────────────────────────────────────────────────────
    private Utilisateur getUtilisateurConnecte() {
        try {
            HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                    .getExternalContext().getSession(false);
            if (session == null) return null;
            return (Utilisateur) session.getAttribute("utilisateurConnecte");
        } catch (Exception e) {
            return null;
        }
    }

    private Entreprise getEntrepriseConnectee() {
        Utilisateur u = getUtilisateurConnecte();
        return u != null ? u.getEntreprise() : null;
    }

    // ────────────────────────────────────────────────────────────────
    // CHARGEMENT
    // ────────────────────────────────────────────────────────────────
    public void chargerDonnees() {
        Entreprise entreprise = getEntrepriseConnectee();
        if (entreprise == null) return;

        try {
            // Employés actifs = ceux qui ont un contrat ACTIF
            employesActifs    = employeDAO.countActifsParEntreprise(entreprise);

            // Contrats
            contratsActifs    = contratDAO.countActifsParEntreprise(entreprise);
            contratsSuspendus = contratDAO.countSuspendusParEntreprise(entreprise);

            // Comptes bancaires en attente de validation RH
            demandesEnAttente = compteBancaireDAO.countEnAttente();

            // 5 derniers employés ajoutés
            derniersEmployes  = employeDAO.findDerniersParEntreprise(entreprise, 5);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void rafraichir() {
        chargerDonnees();
    }

    // ────────────────────────────────────────────────────────────────
    // GETTERS
    // ────────────────────────────────────────────────────────────────
    public Long getEmployesActifs()            { return employesActifs; }
    public Long getContratsActifs()            { return contratsActifs; }
    public Long getContratsSuspendus()         { return contratsSuspendus; }
    public Long getDemandesEnAttente()         { return demandesEnAttente; }
    public List<Employe> getDerniersEmployes() { return derniersEmployes; }
}
