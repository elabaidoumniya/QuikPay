package oi.hamadeni.quikpay.bean;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import oi.hamadeni.quikpay.dao.TransactionDAO;
import oi.hamadeni.quikpay.entity.Employe;
import oi.hamadeni.quikpay.entity.Transaction;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.enums.Role;
import oi.hamadeni.quikpay.enums.StatutTransaction;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Named("historiqueBean")
@RequestScoped
public class HistoriqueBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private TransactionDAO transactionDAO;

    @Inject
    private AuthBean authBean;

    // ─── Employé connecté ─────────────────────────────────────
    private Employe employe;

    // ─── Filtres ──────────────────────────────────────────────
    private int    moisSelectionne;
    private int    anneeSelectionnee;
    private String statutSelectionne = "TOUS";

    // ─── Données affichées ────────────────────────────────────
    private List<Transaction> transactions = new ArrayList<>();

    // ─── Résumé du mois ───────────────────────────────────────
    private Double totalRetraits;
    private Long   nbEnAttente;
    private Double fraisService;

    // ─── Graphique Chart.js ───────────────────────────────────
    private String chartLabels;
    private String chartValeurs;

    // ─── Constante frais ──────────────────────────────────────
    private static final Double FRAIS_PAR_RETRAIT = 10.0;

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

        moisSelectionne   = LocalDate.now().getMonthValue();
        anneeSelectionnee = LocalDate.now().getYear();

        chargerDonnees();
    }

    // ────────────────────────────────────────────────────────────
    // CHARGER LES DONNÉES SELON FILTRES
    // ────────────────────────────────────────────────────────────
    public void chargerDonnees() {
        if (employe == null) return;

        // ── Transactions selon filtre statut ──────────────────
        if ("TOUS".equals(statutSelectionne)) {
            transactions = transactionDAO
                    .findByEmployeIdAndMois(employe.getId(),
                            moisSelectionne, anneeSelectionnee);
        } else {
            transactions = transactionDAO
                    .findByEmployeIdAndMoisAndStatut(employe.getId(),
                            moisSelectionne, anneeSelectionnee,
                            StatutTransaction.valueOf(statutSelectionne));
        }

        // ── Résumé du mois ────────────────────────────────────
        totalRetraits = transactionDAO
                .getTotalRetraitsByEmployeIdAndMois(employe.getId(),
                        moisSelectionne, anneeSelectionnee);

        nbEnAttente = transactionDAO
                .getNbEnAttenteByEmployeIdAndMois(employe.getId(),
                        moisSelectionne, anneeSelectionnee);

        fraisService = (double) transactions.stream()
                .filter(t -> StatutTransaction.VALIDEE.equals(t.getStatut())
                        || StatutTransaction.TRANSFERE.equals(t.getStatut()))
                .count() * FRAIS_PAR_RETRAIT;

        // ── Graphique ─────────────────────────────────────────
        construireGraphique();
    }

    // ────────────────────────────────────────────────────────────
    // GRAPHIQUE CHART.JS — génère JSON pour le frontend
    // ────────────────────────────────────────────────────────────
    private void construireGraphique() {
        int nbJours = java.time.YearMonth.of(anneeSelectionnee,
                moisSelectionne).lengthOfMonth();

        StringBuilder labels  = new StringBuilder("[");
        StringBuilder valeurs = new StringBuilder("[");

        for (int jour = 1; jour <= nbJours; jour++) {
            final int j = jour;
            double total = transactions.stream()
                    .filter(t -> t.getDateDemande().getDayOfMonth() == j)
                    .mapToDouble(Transaction::getMontant)
                    .sum();
            labels.append("'").append(jour).append("'");
            valeurs.append(total);
            if (jour < nbJours) {
                labels.append(",");
                valeurs.append(",");
            }
        }

        labels.append("]");
        valeurs.append("]");

        chartLabels  = labels.toString();
        chartValeurs = valeurs.toString();
    }

    // ────────────────────────────────────────────────────────────
    // NAVIGATION MOIS
    // ────────────────────────────────────────────────────────────
    public void moisPrecedent() {
        if (moisSelectionne == 1) {
            moisSelectionne   = 12;
            anneeSelectionnee--;
        } else {
            moisSelectionne--;
        }
        chargerDonnees();
    }

    public void moisSuivant() {
        LocalDate now = LocalDate.now();
        if (anneeSelectionnee == now.getYear()
                && moisSelectionne == now.getMonthValue()) return;
        if (moisSelectionne == 12) {
            moisSelectionne   = 1;
            anneeSelectionnee++;
        } else {
            moisSelectionne++;
        }
        chargerDonnees();
    }

    // ────────────────────────────────────────────────────────────
    // HELPERS AFFICHAGE
    // ────────────────────────────────────────────────────────────
    public String getMoisAnneeLabel() {

        if (moisSelectionne < 1 || moisSelectionne > 12) {
            return "";
        }

        return java.time.Month.of(moisSelectionne)
                .getDisplayName(java.time.format.TextStyle.FULL,
                        java.util.Locale.FRENCH)
                + " " + anneeSelectionnee;
    }

    public boolean isMoisCourant() {
        LocalDate now = LocalDate.now();
        return moisSelectionne  == now.getMonthValue()
                && anneeSelectionnee == now.getYear();
    }

    // ────────────────────────────────────────────────────────────
    // GETTERS & SETTERS
    // ────────────────────────────────────────────────────────────
    public Employe getEmploye()                        { return employe; }
    public List<Transaction> getTransactions()         { return transactions; }
    public Double getTotalRetraits()                   { return totalRetraits; }
    public Long getNbEnAttente()                       { return nbEnAttente; }
    public Double getFraisService()                    { return fraisService; }
    public int getMoisSelectionne()                    { return moisSelectionne; }
    public void setMoisSelectionne(int m)              { this.moisSelectionne = m; }
    public int getAnneeSelectionnee()                  { return anneeSelectionnee; }
    public void setAnneeSelectionnee(int a)            { this.anneeSelectionnee = a; }
    public String getStatutSelectionne()               { return statutSelectionne; }
    public void setStatutSelectionne(String s)         { this.statutSelectionne = s; }
    public String getMoisAnnee()                       { return getMoisAnneeLabel(); }
    public String getChartLabels()                     { return chartLabels; }
    public String getChartValeurs()                    { return chartValeurs; }
}