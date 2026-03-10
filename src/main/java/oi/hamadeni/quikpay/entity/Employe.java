package oi.hamadeni.quikpay.entity;
import oi.hamadeni.quikpay.entity.Contrat;
import oi.hamadeni.quikpay.enums.Role;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "employes")
@DiscriminatorValue("EMPLOYE")
public class Employe extends Utilisateur implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "cin", nullable = false, unique = true, length = 20)
    private String cin;

    @Column(name = "date_naissance", nullable = false)
    private LocalDate dateNaissance;

    @Column(name = "adresse", length = 255)
    private String adresse;

    @Column(name = "date_embauche", nullable = false)
    private LocalDate dateEmbauche;

    // ─── Relations ───────────────────────────────────────────────

//    @OneToOne(mappedBy = "employe",
//            cascade = CascadeType.ALL,
//            fetch = FetchType.LAZY,
//            orphanRemoval = true)
//    private Contrat contrat;
//
//    @OneToMany(mappedBy = "employe",
//            cascade = CascadeType.ALL,
//            fetch = FetchType.LAZY,
//            orphanRemoval = true)
//    private List<CompteBancaire> comptesBancaires = new ArrayList<>();

    // ─── Constructeurs ───────────────────────────────────────────
    public Employe() {}

    public Employe(String email, String password, String nom, String prenom,
                   Role role, String cin, LocalDate dateNaissance,
                   String adresse, LocalDate dateEmbauche) {
        super(email, password, nom, prenom, role);
        this.cin           = cin;
        this.dateNaissance = dateNaissance;
        this.adresse       = adresse;
        this.dateEmbauche  = dateEmbauche;
    }

    // ─── Helpers pour maintenir la cohérence bidirectionnelle ────

//    public void setContrat(Contrat contrat) {
//        this.contrat = contrat;
//        if (contrat != null) contrat.setEmploye(this);
//    }
//
//    public void addCompteBancaire(CompteBancaire compte) {
//        comptesBancaires.add(compte);
//        compte.setEmploye(this);
//    }
//
//    public void removeCompteBancaire(CompteBancaire compte) {
//        comptesBancaires.remove(compte);
//        compte.setEmploye(null);
//    }

    // ─── Getters & Setters ───────────────────────────────────────
    public String getCin()                        { return cin; }
    public void setCin(String cin)                { this.cin = cin; }

    public LocalDate getDateNaissance()           { return dateNaissance; }
    public void setDateNaissance(LocalDate date)  { this.dateNaissance = date; }

    public String getAdresse()                    { return adresse; }
    public void setAdresse(String adresse)        { this.adresse = adresse; }

    public LocalDate getDateEmbauche()            { return dateEmbauche; }
    public void setDateEmbauche(LocalDate date)   { this.dateEmbauche = date; }

//    public Contrat getContrat()                   { return contrat; }
//
//    public List<CompteBancaire> getComptesBancaires() { return comptesBancaires; }
//    public void setComptesBancaires(List<CompteBancaire> comptes) {
//        this.comptesBancaires = comptes;
//    }

    @Override
    public String toString() {
        return "Employe{id=" + getId() + ", cin='" + cin +
                "', nom='" + getNom() + "', role=" + getRole() + "}";
    }
}