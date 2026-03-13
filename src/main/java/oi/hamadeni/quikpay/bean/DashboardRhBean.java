package oi.hamadeni.quikpay.bean;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import oi.hamadeni.quikpay.dao.EmployeDAO;
import oi.hamadeni.quikpay.entity.Employe;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.entity.Entreprise;
import java.io.Serializable;
import java.util.List;

@Named("dashboardRhBean")
@SessionScoped
public class DashboardRhBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private EmployeDAO employeDAO;

    private Long employesActifs = 0L;
    private List<Employe> derniersEmployes;

    @PostConstruct
    public void init() {
        chargerDonnees();
    }

    private Utilisateur getUtilisateurConnecte() {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
            if (session == null) return null;
            return (Utilisateur) session.getAttribute("utilisateurConnecte");
        } catch (Exception e) {
            return null;
        }
    }

    private Entreprise getEntrepriseConnectee() {
        Utilisateur utilisateur = getUtilisateurConnecte();
        return utilisateur != null ? utilisateur.getEntreprise() : null;
    }

    public void chargerDonnees() {
        Entreprise entreprise = getEntrepriseConnectee();
        if (entreprise == null) return;

        try {
            // Stats disponibles dans EmployeDAO
            employesActifs = employeDAO.countActifsParEntreprise(entreprise);
            derniersEmployes = employeDAO.findDerniersParEntreprise(entreprise, 5);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void rafraichir() {
        chargerDonnees();
    }

    // Getters
    public Long getEmployesActifs() { return employesActifs; }
    public List<Employe> getDerniersEmployes() { return derniersEmployes; }

    // Stats statiques pour l'instant (à rendre dynamiques plus tard)
    public Long getContratsActifs() { return 44L; }
    public Long getContratsSuspendus() { return 3L; }
    public Long getDemandesEnAttente() { return 8L; }
    public Double getVolumeRetraitsMois() { return 15000.0; }
    public Integer getNombreRetraitsMois() { return 12; }
}