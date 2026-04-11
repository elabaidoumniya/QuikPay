package oi.hamadeni.quikpay.entity;

import jakarta.persistence.*;
import oi.hamadeni.quikpay.enums.Role;

import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "utilisateurs")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Utilisateur implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "nom", nullable = false, length = 50)
    private String nom;

    @Column(name = "prenom", nullable = false, length = 50)
    private String prenom;
    @Column(name = "telephone", length = 20)
    private String telephone;

    @Column(name = "date_creation", nullable = false)
    private LocalDate dateCreation;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    private Role role;
    //les relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entreprise_id", nullable = true)
    private Entreprise entreprise;

    @Column(nullable = false)
  private boolean actif = true;

  public boolean isActif()          { return actif; }
   public void    setActif(boolean v){ this.actif = v; }

    protected Utilisateur() {}

    protected Utilisateur(String email, String password, String nom, String prenom, Role role) {
        this.email    = email;
        this.password = password;
        this.nom      = nom;
        this.prenom   = prenom;
        this.role     = role;
    }

    public Long getId()                   { return id; }

    public String getEmail()              { return email; }
    public void setEmail(String email)    { this.email = email; }

    public String getPassword()           { return password; }
    public void setPassword(String pwd)   { this.password = pwd; }

    public String getNom()                { return nom; }
    public void setNom(String nom)        { this.nom = nom; }

    public String getPrenom()             { return prenom; }
    public void setPrenom(String prenom)  { this.prenom = prenom; }

    public Role getRole()                 { return role; }
    public void setRole(Role role)        { this.role = role; }

    @Override
    public String toString() {
        return "Utilisateur{id=" + id + ", email='" + email +
                "', nom='" + nom + "', prenom='" + prenom +
                "', role=" + role + "}";
    }
    //helpers bidirectionnels
    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }
    @PrePersist
    public void prePersist() {
        this.dateCreation = LocalDate.now();
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }
}