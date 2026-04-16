package oi.hamadeni.quikpay.service;

import oi.hamadeni.quikpay.dao.NotificationDAO;
import oi.hamadeni.quikpay.entity.Notification;
import oi.hamadeni.quikpay.enums.NotificationType;
import oi.hamadeni.quikpay.websocket.SessionRegistry;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.websocket.Session;

import java.util.List;

@Stateless
public class NotificationService {

    @Inject
    private SessionRegistry sessionRegistry;

    @Inject
    private NotificationDAO notificationDAO;

    // ─── Envoyer une notification ─────────────────────────────────────────────

    public void sendToUser(String userId, NotificationType type, String content) {

        // 1. Persister en base
        Notification notification = new Notification(userId, type, content);
        notificationDAO.save(notification);

        // 2. Envoyer en temps réel si l'utilisateur est connecté
        for (Session session : sessionRegistry.getSessions(userId)) {
            if (session.isOpen()) {
                session.getAsyncRemote().sendObject(notification);
            }
        }
    }

    // ─── Récupérer les notifications ──────────────────────────────────────────

    public List<Notification> getAll(String userId) {
        return notificationDAO.findByUserId(userId);
    }

    public List<Notification> getUnread(String userId) {
        return notificationDAO.findUnread(userId);
    }

    public long countUnread(String userId) {
        return notificationDAO.countUnread(userId);
    }

    // ─── Marquer comme lu ─────────────────────────────────────────────────────

    public void markAsRead(Long notificationId) {
        Notification notification = notificationDAO.findById(notificationId);
        if (notification != null) {
            notification.marquerCommeLu();
            notificationDAO.update(notification);
        }
    }

    public void markAllAsRead(String userId) {
        List<Notification> unread = notificationDAO.findUnread(userId);
        for (Notification notification : unread) {
            notification.marquerCommeLu();
            notificationDAO.update(notification);
        }
    }

    // ─── Supprimer ────────────────────────────────────────────────────────────

    public void delete(Long notificationId) {
        notificationDAO.delete(notificationId);
    }

    public void deleteAll(String userId) {
        notificationDAO.deleteAllByUserId(userId);
    }
}
