package oi.hamadeni.quikpay.entity;
import jakarta.persistence.*;
import oi.hamadeni.quikpay.enums.StatutContrat;

import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "contrat")
public class Contrat implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="type_contrat", length = 50)
    private String typeContrat;
    private String poste;
    @Column(name="salaire_net")
    private Double salaireNet;
    @Column(name = "date_debut")
    private LocalDate dateDebut;
    @Column(name = "date_fin")
    private LocalDate dateFin;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private StatutContrat statut;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="id_employe")
    private Employe employe;

    public Contrat() {}

    public Contrat(String typeContrat, StatutContrat statut, LocalDate dateFin, LocalDate dateDebut, Double salaireNet, String poste, Employe employe) {
        this.typeContrat = typeContrat;
        this.statut = statut;
        this.dateFin = dateFin;
        this.dateDebut = dateDebut;
        this.salaireNet = salaireNet;
        this.poste = poste;
        this.employe = employe;
    }

    public Long getId() {
        return id;
    }

    public String getTypeContrat() {
        return typeContrat;
    }

    public String getPoste() {
        return poste;
    }

    public Double getSalaireNet() {
        return salaireNet;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public StatutContrat getStatut() {
        return statut;
    }

    public Employe getEmploye() {
        return employe;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setEmploye(Employe e) {
        this.employe= e;
    }

    public void setStatut(StatutContrat statut) {
        this.statut = statut;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public void setSalaireNet(Double salaireNet) {
        this.salaireNet = salaireNet;
    }

    public void setPoste(String poste) {
        this.poste = poste;
    }

    public void setTypeContrat(String typeContrat) {
        this.typeContrat = typeContrat;
    }
}
