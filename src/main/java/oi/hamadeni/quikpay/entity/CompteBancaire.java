package oi.hamadeni.quikpay.entity;


import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "comptes_bancaires")
public class CompteBancaire implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "iban", nullable = false, unique = true, length = 34)
    private String iban;                  // max 34 chars selon norme ISO 13616

    @Column(name = "bic_swift", nullable = false, length = 11)
    private String bicSwift;              // 8 ou 11 caractères selon norme ISO 9362

    @Column(name = "titulaire", nullable = false, length = 100)
    private String titulaire;             // nom complet du titulaire du compte

    @Column(name = "nom_banque", nullable = false, length = 100)
    private String nomBanque;

    @Column(name = "est_principal", nullable = false)
    private Boolean estPrincipal = false; // un seul compte principal par employé

    @Column(name = "est_valide", nullable = false)
    private Boolean estValide = false;    // false par défaut → en attente de validation RH

    @Column(name = "est_rejete", nullable = false)
    private Boolean estRejete = false;    // true = rejeté par le RH

    @Column(name = "date_creation", nullable = false)
    private LocalDate dateCreation;

    // ─── Relation ManyToOne — FK vers employes ───────────────────
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    @OneToMany(mappedBy = "compteBancaire")
    private List<Transaction> transactions = new ArrayList<>();

    // ─── Constructeurs ───────────────────────────────────────────
    public CompteBancaire() {}

    public CompteBancaire(String iban, String bicSwift, String titulaire,
                          String nomBanque, Boolean estPrincipal,
                          Boolean estValide, LocalDate dateCreation) {
        this.iban         = iban;
        this.bicSwift     = bicSwift;
        this.titulaire    = titulaire;
        this.nomBanque    = nomBanque;
        this.estPrincipal = estPrincipal;
        this.estValide    = estValide;
        this.estRejete    = false;
        this.dateCreation = dateCreation;
    }

    // ─── Getters & Setters ───────────────────────────────────────
    public Long getId()                               { return id; }

    public String getIban()                           { return iban; }
    public void setIban(String iban)                  { this.iban = iban; }

    public String getBicSwift()                       { return bicSwift; }
    public void setBicSwift(String bicSwift)          { this.bicSwift = bicSwift; }

    public String getTitulaire()                      { return titulaire; }
    public void setTitulaire(String titulaire)        { this.titulaire = titulaire; }

    public String getNomBanque()                      { return nomBanque; }
    public void setNomBanque(String nomBanque)        { this.nomBanque = nomBanque; }

    public Boolean getEstPrincipal()                  { return estPrincipal; }
    public void setEstPrincipal(Boolean estPrincipal) { this.estPrincipal = estPrincipal; }

    public Boolean getEstValide()                     { return estValide; }
    public void setEstValide(Boolean estValide)       { this.estValide = estValide; }

    public Boolean getEstRejete()                     { return estRejete != null && estRejete; }
    public void setEstRejete(Boolean estRejete)       { this.estRejete = estRejete; }

    public LocalDate getDateCreation()                { return dateCreation; }
    public void setDateCreation(LocalDate date)       { this.dateCreation = date; }

    public Employe getEmploye()                       { return employe; }
    public void setEmploye(Employe employe)           { this.employe = employe; }

    public List<Transaction> getTransactions()        { return transactions; }
    public void setTransactions(List<Transaction> t)  { this.transactions = t; }

    // ─── Lifecycle : date_creation auto à la persistance ─────────
    @PrePersist
    protected void onCreate() {
        if (this.dateCreation == null) {
            this.dateCreation = LocalDate.now();
        }
        if (this.estRejete == null)    this.estRejete    = false;
        if (this.estValide == null)    this.estValide    = false;
        if (this.estPrincipal == null) this.estPrincipal = false;
    }

    // ─── Méthodes utilitaires ─────────────────────────────────────

    /** Retourne un libellé court pour l'affichage dans les listes déroulantes. */
    public String getDisplayCompte() {
        if (nomBanque == null) nomBanque = "";
        if (iban == null || iban.length() < 4) return nomBanque;
        String last4 = iban.substring(iban.length() - 4);
        return nomBanque + " •••• " + last4;
    }

    /** Label lisible du statut de validation. */
    public String getStatutLabel() {
        if (Boolean.TRUE.equals(estRejete))  return "REJETÉ";
        if (!Boolean.TRUE.equals(estValide)) return "EN ATTENTE DE VALIDATION";
        if (Boolean.TRUE.equals(estPrincipal)) return "PRINCIPAL & VALIDE";
        return "VALIDE";
    }

    /** Style CSS inline associé au statut (utilisé côté employé). */
    public String getStatutStyle() {
        if (Boolean.TRUE.equals(estRejete))  return "background:rgba(192,57,43,0.15);color:#e74c3c;";
        if (!Boolean.TRUE.equals(estValide)) return "background:#fff3cd;color:#856404;";
        if (Boolean.TRUE.equals(estPrincipal)) return "background:#d4edda;color:#155724;";
        return "background:#cce5ff;color:#004085;";
    }

    @Override
    public String toString() {
        return "CompteBancaire{" +
                "id="            + id           +
                ", iban='"       + iban         + '\'' +
                ", bicSwift='"   + bicSwift     + '\'' +
                ", titulaire='"  + titulaire    + '\'' +
                ", nomBanque='"  + nomBanque    + '\'' +
                ", principal="   + estPrincipal +
                ", valide="      + estValide    +
                ", rejete="      + estRejete    +
                ", creation="    + dateCreation +
                '}';
    }
}