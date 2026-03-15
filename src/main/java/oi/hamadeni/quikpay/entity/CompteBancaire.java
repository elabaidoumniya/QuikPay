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
    private Boolean estValide = true;     // false = compte désactivé

    @Column(name = "date_creation", nullable = false)
    private LocalDate dateCreation;

    // ─── Relation ManyToOne — FK vers employes ───────────────────
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employe_id", nullable = false)
    private Employe employe;

    @OneToMany(mappedBy = "compteBancaire")
    private List<Transaction> transactions=new ArrayList<>();

    // ─── Constructeurs ───────────────────────────────────────────
    public CompteBancaire() {}

    public CompteBancaire(String iban, String bicSwift, String titulaire,
                          String nomBanque, Boolean estPrincipal,
                          Boolean estValide, LocalDate dateCreation) {
        this.iban          = iban;
        this.bicSwift      = bicSwift;
        this.titulaire     = titulaire;
        this.nomBanque     = nomBanque;
        this.estPrincipal  = estPrincipal;
        this.estValide     = estValide;
        this.dateCreation  = dateCreation;
    }

    // ─── Getters & Setters ───────────────────────────────────────
    public Long getId()                              { return id; }

    public String getIban()                          { return iban; }
    public void setIban(String iban)                 { this.iban = iban; }

    public String getBicSwift()                      { return bicSwift; }
    public void setBicSwift(String bicSwift)         { this.bicSwift = bicSwift; }

    public String getTitulaire()                     { return titulaire; }
    public void setTitulaire(String titulaire)       { this.titulaire = titulaire; }

    public String getNomBanque()                     { return nomBanque; }
    public void setNomBanque(String nomBanque)       { this.nomBanque = nomBanque; }

    public Boolean getEstPrincipal()                 { return estPrincipal; }
    public void setEstPrincipal(Boolean estPrincipal){ this.estPrincipal = estPrincipal; }

    public Boolean getEstValide()                    { return estValide; }
    public void setEstValide(Boolean estValide)      { this.estValide = estValide; }

    public LocalDate getDateCreation()               { return dateCreation; }
    public void setDateCreation(LocalDate date)      { this.dateCreation = date; }

    public Employe getEmploye()                      { return employe; }
    public void setEmploye(Employe employe)          { this.employe = employe; }

    // ─── Lifecycle : date_creation auto à la persistance ─────────
    @PrePersist
    protected void onCreate() {
        if (this.dateCreation == null) {
            this.dateCreation = LocalDate.now();
        }
    }

    @Override
    public String toString() {
        return "CompteBancaire{" +
                "id="           + id            +
                ", iban='"      + iban          + '\'' +
                ", bicSwift='"  + bicSwift      + '\'' +
                ", titulaire='" + titulaire     + '\'' +
                ", nomBanque='" + nomBanque     + '\'' +
                ", principal="  + estPrincipal  +
                ", valide="     + estValide     +
                ", creation="   + dateCreation  +
                '}';
    }
    public String getDisplayCompte() {

        if (nomBanque == null) {
            nomBanque = "";
        }

        if (iban == null || iban.length() < 4) {
            return nomBanque;
        }

        String last4 = iban.substring(iban.length() - 4);

        return nomBanque + " •••• " + last4;
    }
    // ─── Label statut pour affichage ─────────────────────────────
    public String getStatutLabel() {
        if (!estValide)   return "EN ATTENTE DE VALIDATION";
        if (estPrincipal) return "PRINCIPAL & VALIDE";
        return "VALIDE";
    }

    public String getStatutStyle() {
        if (!estValide)   return "background:#fff3cd;color:#856404;";
        if (estPrincipal) return "background:#d4edda;color:#155724;";
        return "background:#cce5ff;color:#004085;";
    }
}
