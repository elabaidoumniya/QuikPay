package oi.hamadeni.quikpay.entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "regles_entreprise")
public class RegleEntreprise implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "entreprise_id", nullable = false, unique = true)
    private Entreprise entreprise;

    @Column(name = "pourcentage_salaire_max")
    private Double pourcentageSalaireMax;

    @Column(name = "nb_retrait_max_mois")
    private Integer nbRetraitMaxMois;

    @Column(name = "jour_cloture_mensuelle")
    private Integer jourClotureMensuelle;

    @Column(name = "plafond_montant_retrait")
    private Double plafondMontantRetrait;

    // ── Constructeurs ─────────────────────────────────────────────
    public RegleEntreprise() {}

    public RegleEntreprise(Double pourcentageSalaireMax, Integer nbRetraitMaxMois,
                           Integer jourClotureMensuelle, Double plafondMontantRetrait) {
        this.pourcentageSalaireMax = pourcentageSalaireMax;
        this.nbRetraitMaxMois      = nbRetraitMaxMois;
        this.jourClotureMensuelle  = jourClotureMensuelle;
        this.plafondMontantRetrait = plafondMontantRetrait;
    }

    // ── Getters & Setters ─────────────────────────────────────────
    public Long getId()                   { return id; }
    public void setId(Long id)            { this.id = id; }

    public Entreprise getEntreprise()     { return entreprise; }

    // ← Simplifié : plus de référence croisée vers Entreprise
    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
    }

    public Double getPourcentageSalaireMax()                          { return pourcentageSalaireMax; }
    public void   setPourcentageSalaireMax(Double v)                  { this.pourcentageSalaireMax = v; }

    public Integer getNbRetraitMaxMois()                              { return nbRetraitMaxMois; }
    public void    setNbRetraitMaxMois(Integer v)                     { this.nbRetraitMaxMois = v; }

    public Integer getJourClotureMensuelle()                          { return jourClotureMensuelle; }
    public void    setJourClotureMensuelle(Integer v)                 { this.jourClotureMensuelle = v; }

    public Double getPlafondMontantRetrait()                          { return plafondMontantRetrait; }
    public void   setPlafondMontantRetrait(Double v)                  { this.plafondMontantRetrait = v; }
}
