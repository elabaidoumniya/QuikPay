package oi.hamadeni.quikpay.entity;


import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "regles_entreprise")
public class RegleEntreprise implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "pourcentage_salaire_max", nullable = false)
    private Double pourcentageSalaireMax;      // ex: 50.0 → l'employé peut retirer max 50% de son salaire

    @Column(name = "nb_retrait_max_mois", nullable = false)
    private Integer nbRetraitMaxMois;          // ex: 3 → max 3 retraits par mois

    @Column(name = "jour_cloture_mensuelle", nullable = false)
    private Integer jourClotureMensuelle;      // ex: 25 → clôture le 25 de chaque mois

    @Column(name = "plafond_montant_retrait", nullable = false)
    private Double plafondMontantRetrait;      // ex: 5000.0 → max 5000 DH par retrait

    // ─── Relation OneToOne → Entreprise (côté propriétaire) ──────
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entreprise_id", nullable = false, unique = true)
    private Entreprise entreprise;

    // ─── Constructeurs ───────────────────────────────────────────
    public RegleEntreprise() {}

    public RegleEntreprise(Double pourcentageSalaireMax, Integer nbRetraitMaxMois,
                           Integer jourClotureMensuelle, Double plafondMontantRetrait) {
        this.pourcentageSalaireMax = pourcentageSalaireMax;
        this.nbRetraitMaxMois      = nbRetraitMaxMois;
        this.jourClotureMensuelle  = jourClotureMensuelle;
        this.plafondMontantRetrait = plafondMontantRetrait;
    }

    // ─── Getters & Setters ───────────────────────────────────────
    public Long getId()                                          { return id; }

    public Double getPourcentageSalaireMax()                     { return pourcentageSalaireMax; }
    public void setPourcentageSalaireMax(Double pourcentage)     { this.pourcentageSalaireMax = pourcentage; }

    public Integer getNbRetraitMaxMois()                         { return nbRetraitMaxMois; }
    public void setNbRetraitMaxMois(Integer nb)                  { this.nbRetraitMaxMois = nb; }

    public Integer getJourClotureMensuelle()                     { return jourClotureMensuelle; }
    public void setJourClotureMensuelle(Integer jour)            { this.jourClotureMensuelle = jour; }

    public Double getPlafondMontantRetrait()                     { return plafondMontantRetrait; }
    public void setPlafondMontantRetrait(Double plafond)         { this.plafondMontantRetrait = plafond; }

    public Entreprise getEntreprise()                            { return entreprise; }
    public void setEntreprise(Entreprise entreprise)             { this.entreprise = entreprise; }

    @Override
    public String toString() {
        return "RegleEntreprise{" +
                "id="                    + id                    +
                ", pourcentageMax="      + pourcentageSalaireMax +
                ", nbRetraitMax="        + nbRetraitMaxMois      +
                ", jourCloture="         + jourClotureMensuelle  +
                ", plafondRetrait="      + plafondMontantRetrait +
                '}';
    }
}
