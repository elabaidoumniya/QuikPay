package oi.hamadeni.quikpay.websocket;
import jakarta.websocket.Session;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import jakarta.websocket.server.PathParam;

@ServerEndpoint(
        value = "/notifications/{userId}",
        encoders = NotificationEncoder.class
)
@ApplicationScoped
public class NotificationEndpoint {

    @Inject
    private SessionRegistry sessionRegistry;

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") String userId) {
        sessionRegistry.add(userId, session);
    }

    @OnClose
    public void onClose(Session session, @PathParam("userId") String userId) {
        sessionRegistry.remove(userId, session);
    }

    @OnError
    public void onError(Session session, Throwable t) {
        // log erreur
    }
}