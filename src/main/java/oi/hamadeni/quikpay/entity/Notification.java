package oi.hamadeni.quikpay.entity;
import oi.hamadeni.quikpay.enums.NotificationType;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 100)
    private NotificationType type;

    @Column(name = "content", nullable = false, length = 500)
    private String content;

    @Column(name = "lu", nullable = false)
    private boolean lu = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    // ─── Constructeurs ────────────────────────────────────────────────────────

    public Notification() {}

    public Notification(String userId, NotificationType type, String content) {
        this.userId    = userId;
        this.type      = type;
        this.content   = content;
        this.createdAt = LocalDateTime.now();
    }

    // ─── Lifecycle ────────────────────────────────────────────────────────────

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    // ─── Méthode métier ───────────────────────────────────────────────────────

    public void marquerCommeLu() {
        this.lu      = true;
        this.readAt  = LocalDateTime.now();
    }

    // ─── Getters / Setters ────────────────────────────────────────────────────

    public Long getId()                        { return id; }

    public String getUserId()                  { return userId; }
    public void setUserId(String userId)       { this.userId = userId; }

    public NotificationType getType()          { return type; }
    public void setType(NotificationType type) { this.type = type; }

    public String getContent()                 { return content; }
    public void setContent(String content)     { this.content = content; }

    public boolean isLu()                      { return lu; }
    public void setLu(boolean lu)              { this.lu = lu; }

    public LocalDateTime getCreatedAt()        { return createdAt; }

    public LocalDateTime getReadAt()           { return readAt; }
    public void setReadAt(LocalDateTime readAt){ this.readAt = readAt; }

    // ─── toString ─────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", type=" + type +
                ", lu=" + lu +
                ", createdAt=" + createdAt +
                '}';
    }
}