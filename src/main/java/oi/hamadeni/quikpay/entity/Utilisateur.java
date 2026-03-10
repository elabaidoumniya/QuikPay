package oi.hamadeni.quikpay.entity;

import jakarta.persistence.*;
import oi.hamadeni.quikpay.enums.Role;

import java.io.Serializable;

@Entity
@Table(name = "utilisateurs")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "type_utilisateur", discriminatorType = DiscriminatorType.STRING)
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

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    private Role role;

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
}