package oi.hamadeni.quikpay.entity;


import jakarta.persistence.*;
import oi.hamadeni.quikpay.enums.Role;

import java.io.Serializable;

@Entity
@Table(name = "rh")
@PrimaryKeyJoinColumn(name = "id")
public class RH extends Utilisateur implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "departement", nullable = false, length = 100)
    private String departement;

    @Column(name = "ligne_directe", length = 20)
    private String ligneDirecte;

    // ─── Constructeurs ───────────────────────────────────────────
    public RH() {}

    public RH(String email, String password, String nom, String prenom,
              String departement, String ligneDirecte) {
        super(email, password, nom, prenom, Role.RH);
        this.departement  = departement;
        this.ligneDirecte = ligneDirecte;
    }

    // ─── Getters & Setters ───────────────────────────────────────
    public String getDepartement()                  { return departement; }
    public void setDepartement(String departement)  { this.departement = departement; }

    public String getLigneDirecte()                 { return ligneDirecte; }
    public void setLigneDirecte(String ligne)       { this.ligneDirecte = ligne; }

    @Override
    public String toString() {
        return "RH{" +
                "id="             + getId()      +
                ", nom='"         + getNom()     + '\'' +
                ", prenom='"      + getPrenom()  + '\'' +
                ", departement='" + departement  + '\'' +
                ", ligneDirecte='"+ ligneDirecte + '\'' +
                '}';
    }
}
