package oi.hamadeni.quikpay.entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "entreprises")
public class Entreprise implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nom", nullable = false, length = 150)
    private String nom;

    @Column(name = "siret", nullable = false, unique = true, length = 14)
    private String siret;

    @Column(name = "siren", nullable = false, unique = true, length = 9)
    private String siren;

    @Column(name = "email", nullable = true, unique = true, length = 100)
    private String email;

    @Column(name = "telephone", length = 20)
    private String telephone;

    @Column(name = "adresse", length = 255)
    private String adresse;

    @Column(name = "secteur_activite", length = 100)
    private String secteurActivite;

    // ── Constructeurs ─────────────────────────────────────────────
    public Entreprise() {}

    public Entreprise(String nom, String siret, String siren,
                      String email, String telephone, String adresse,
                      String siteWeb, String secteurActivite) {
        this.nom             = nom;
        this.siret           = siret;
        this.siren           = siren;
        this.email           = email;
        this.telephone       = telephone;
        this.adresse         = adresse;
        this.secteurActivite = secteurActivite;
    }

    // ── Getters & Setters ─────────────────────────────────────────
    public Long getId()                                    { return id; }

    public String getNom()                                 { return nom; }
    public void   setNom(String nom)                       { this.nom = nom; }

    public String getSiret()                               { return siret; }
    public void   setSiret(String siret)                   { this.siret = siret; }

    public String getSiren()                               { return siren; }
    public void   setSiren(String siren)                   { this.siren = siren; }

    public String getEmail()                               { return email; }
    public void   setEmail(String email)                   { this.email = email; }

    public String getTelephone()                           { return telephone; }
    public void   setTelephone(String telephone)           { this.telephone = telephone; }

    public String getAdresse()                             { return adresse; }
    public void   setAdresse(String adresse)               { this.adresse = adresse; }

    public String getSecteurActivite()                     { return secteurActivite; }
    public void   setSecteurActivite(String secteur)       { this.secteurActivite = secteur; }

    @Override
    public String toString() {
        return "Entreprise{id=" + id +
                ", nom='"   + nom   + '\'' +
                ", siret='" + siret + '\'' +
                '}';
    }
}