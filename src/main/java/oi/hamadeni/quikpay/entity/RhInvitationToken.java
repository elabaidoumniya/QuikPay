package oi.hamadeni.quikpay.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;


@Entity
@Table(name = "rh_invitation_tokens")
public class RhInvitationToken implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Durée de validité en heures */
    public static final int EXPIRY_HOURS = 24;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 128)
    private String token;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private boolean utilise = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (expiresAt == null) {
            expiresAt = createdAt.plusHours(EXPIRY_HOURS);
        }
    }

    public boolean isValide() {
        return !utilise && LocalDateTime.now().isBefore(expiresAt);
    }

    // ── Getters & Setters ─────────────────────────────────────────
    public Long getId()                                      { return id; }
    public String getToken()                                 { return token; }
    public void   setToken(String token)                     { this.token = token; }
    public Utilisateur getUtilisateur()                      { return utilisateur; }
    public void        setUtilisateur(Utilisateur u)         { this.utilisateur = u; }
    public LocalDateTime getExpiresAt()                      { return expiresAt; }
    public void          setExpiresAt(LocalDateTime dt)      { this.expiresAt = dt; }
    public boolean isUtilise()                               { return utilise; }
    public void    setUtilise(boolean utilise)               { this.utilise = utilise; }
    public LocalDateTime getCreatedAt()                      { return createdAt; }
}