package oi.hamadeni.quikpay.entity;


import jakarta.persistence.*;
import oi.hamadeni.quikpay.enums.StatutTransaction;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "montant", nullable = false)
    private Double montant;

    @Column(name = "date_demande", nullable = false)
    private LocalDateTime dateDemande;

    @Column(name = "date_effective")
    private LocalDate dateEffective;       // nullable car traitée après la demande

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 30)
    private StatutTransaction statut;

    // ─── Relation ManyToOne → CompteBancaire ─────────────────────
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "compte_bancaire_id", nullable = false)
    private CompteBancaire compteBancaire;

    // ─── Constructeurs ───────────────────────────────────────────
    public Transaction() {}

    public Transaction(Double montant, LocalDateTime dateDemande,
                       LocalDate dateEffective, StatutTransaction statut) {
        this.montant       = montant;
        this.dateDemande   = dateDemande;
        this.dateEffective = dateEffective;
        this.statut        = statut;
    }

    // ─── Lifecycle : date_demande auto à la persistance ──────────
    @PrePersist
    protected void onCreate() {
        if (this.dateDemande == null) {
            this.dateDemande = LocalDateTime.now();
        }
        if (this.statut == null) {
            this.statut = StatutTransaction.EN_ATTENTE;
        }
    }

    // ─── Getters & Setters ───────────────────────────────────────
    public Long getId()                                  { return id; }

    public Double getMontant()                           { return montant; }
    public void setMontant(Double montant)               { this.montant = montant; }

    public LocalDateTime getDateDemande()                { return dateDemande; }
    public void setDateDemande(LocalDateTime date)       { this.dateDemande = date; }

    public LocalDate getDateEffective()                  { return dateEffective; }
    public void setDateEffective(LocalDate date)         { this.dateEffective = date; }

    public StatutTransaction getStatut()                 { return statut; }
    public void setStatut(StatutTransaction statut)      { this.statut = statut; }

    public CompteBancaire getCompteBancaire()             { return compteBancaire; }
    public void setCompteBancaire(CompteBancaire compte)  { this.compteBancaire = compte; }

    @Override
    public String toString() {
        return "Transaction{" +
                "id="             + id            +
                ", montant="      + montant       +
                ", dateDemande="  + dateDemande   +
                ", dateEffective="+ dateEffective +
                ", statut="       + statut        +
                '}';
    }
}
