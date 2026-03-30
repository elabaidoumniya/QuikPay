package oi.hamadeni.quikpay.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;


@Entity
@Table(name = "password_reset_tokens")
public class PasswordResetToken implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Durée de validité du token en minutes */
    public static final int EXPIRY_MINUTES = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Token UUID généré aléatoirement */
    @Column(nullable = false, unique = true, length = 64)
    private String token;

    /** Utilisateur concerné */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    /** Date/heure d'expiration */
    @Column(nullable = false)
    private LocalDateTime expiresAt;

    /** true si le token a déjà été utilisé */
    @Column(nullable = false)
    private boolean utilise = false;

    /** Date de création */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (expiresAt == null) {
            expiresAt = createdAt.plusMinutes(EXPIRY_MINUTES);
        }
    }

    public boolean isValide() {
        return !utilise && LocalDateTime.now().isBefore(expiresAt);
    }


    public Long getId()                           { return id; }

    public String getToken()                      { return token; }
    public void   setToken(String token)          { this.token = token; }

    public Utilisateur getUtilisateur()                       { return utilisateur; }
    public void        setUtilisateur(Utilisateur utilisateur){ this.utilisateur = utilisateur; }

    public LocalDateTime getExpiresAt()                       { return expiresAt; }
    public void          setExpiresAt(LocalDateTime expiresAt){ this.expiresAt = expiresAt; }

    public boolean isUtilise()                    { return utilise; }
    public void    setUtilise(boolean utilise)    { this.utilise = utilise; }

    public LocalDateTime getCreatedAt()           { return createdAt; }
}