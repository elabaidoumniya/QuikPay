package oi.hamadeni.quikpay.bean;



import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import oi.hamadeni.quikpay.entity.Employe;
import oi.hamadeni.quikpay.entity.Notification;
import oi.hamadeni.quikpay.service.NotificationService;

import java.io.Serializable;
import java.util.List;

@Named
@SessionScoped
public class NotificationBean implements Serializable {

    @EJB
    private NotificationService notificationService;



    private List<Notification> notifications;
    private long countUnread;
    private String userId;

    // ─── Init ─────────────────────────────────────────────────────
    @PostConstruct
    public void init() {

    }
    public void initForUser(String userId) {
        this.userId = userId;
        rafraichir();
    }

    // ─── Rafraîchir (appelé aussi depuis WebSocket via JS) ────────
    public void rafraichir() {
        if(userId==null) return;
        notifications = notificationService.getAll(userId);
        countUnread   = notificationService.countUnread(userId);
    }

    // ─── Marquer une notif comme lue ──────────────────────────────
    public void marquerCommeLu(Long notificationId) {
        notificationService.markAsRead(notificationId);
        rafraichir();
    }

    // ─── Tout marquer comme lu ────────────────────────────────────
    public void toutMarquerCommeLu() {
        notificationService.markAllAsRead(userId);
        rafraichir();
    }

    // ─── Getters ──────────────────────────────────────────────────
    public List<Notification> getNotifications() { return notifications; }
    public long getCountUnread()                 { return countUnread; }
    public boolean isHasUnread()                 { return countUnread > 0; }
    public String getUserId() {
        return userId;
    }
}