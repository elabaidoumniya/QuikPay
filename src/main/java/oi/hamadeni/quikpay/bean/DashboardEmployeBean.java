package oi.hamadeni.quikpay.bean;


import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import oi.hamadeni.quikpay.dao.CompteBancaireDAO;
import oi.hamadeni.quikpay.dao.TransactionDAO;
import oi.hamadeni.quikpay.entity.CompteBancaire;
import oi.hamadeni.quikpay.entity.Employe;
import oi.hamadeni.quikpay.entity.Transaction;
import oi.hamadeni.quikpay.service.SalaireService;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.enums.Role;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named("dashboardEmployeBean")
@RequestScoped
public class DashboardEmployeBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private AuthBean authBean;

    @EJB
    private SalaireService salaireService;

    @EJB
    private CompteBancaireDAO compteBancaireDAO;

    @EJB
    private TransactionDAO transactionDAO;

    @Inject
    private NotificationBean notificationBean;

    // ─── Données affichées dans le dashboard ─────────────────────
    private Employe employe;
    private Double  salaireNet;
    private Double  salaireGagne;
    private Double  salaireRetirable;
    private Integer nbRetraitsRestants;
    private List<Transaction> dernieresTransactions = new ArrayList<>();

    // ────────────────────────────────────────────────────────────
    // INIT
    // ────────────────────────────────────────────────────────────
    @PostConstruct
    public void init() {
        // ── Récupérer l'utilisateur depuis la session ─────────────
//        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
//                .getExternalContext()
//                .getSession(false);
//
//        if (session == null) return;

        Utilisateur utilisateur = authBean.getUtilisateurConnecte();

        if (utilisateur == null) {
            System.out.println("DEBUG: Utilisateur non trouvé via JWT");
            return;
        }

        // ── Vérifier que le rôle est bien EMPLOYE ─────────────────
        if (!Role.Employe.equals(utilisateur.getRole())) return;

        employe = (Employe) utilisateur;

        notificationBean.initForUser(String.valueOf(employe.getId()));

        // ── Calculs salaire ───────────────────────────────────────
        salaireNet         = salaireService.getSalaireNet(employe);
        salaireGagne       = salaireService.getSalaireGagne(employe);
        salaireRetirable   = salaireService.getSalaireRetirable(employe);
        nbRetraitsRestants = salaireService.getNbRetraitsRestants(employe);

        // ── 5 dernières transactions du compte principal ──────────
        CompteBancaire comptePrincipal = compteBancaireDAO
                .findComptePrincipalByEmployeId(employe.getId());

        if (comptePrincipal != null) {
            dernieresTransactions = transactionDAO
                    .findDernieresByCompteId(comptePrincipal.getId(), 5);
        }
    }

    // ────────────────────────────────────────────────────────────
    // GETTERS
    // ────────────────────────────────────────────────────────────
    public String getNomComplet() {
        if (employe == null) return "";
        return employe.getPrenom() + " " + employe.getNom();
    }
    public String getInitiales() {
        if (employe == null) return "";

        String prenom = employe.getPrenom();
        String nom = employe.getNom();

        String initialePrenom = prenom != null && !prenom.isEmpty()
                ? prenom.substring(0,1).toUpperCase()
                : "";

        String initialeNom = nom != null && !nom.isEmpty()
                ? nom.substring(0,1).toUpperCase()
                : "";

        return initialePrenom + initialeNom;
    }

    public Employe getEmploye()                         { return employe; }
    public Double getSalaireNet()                       { return salaireNet; }
    public Double getSalaireGagne()                     { return salaireGagne; }
    public Double getSalaireRetirable()                 { return salaireRetirable; }
    public Integer getNbRetraitsRestants()              { return nbRetraitsRestants; }
    public List<Transaction> getDernieresTransactions() { return dernieresTransactions; }
}
