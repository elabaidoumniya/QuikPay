package oi.hamadeni.quikpay.websocket;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.websocket.Session;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class SessionRegistry {

    private final Map<String, Set<Session>> sessions = new ConcurrentHashMap<>();

    public void add(String userId, Session session) {
        sessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(session);
    }

    public void remove(String userId, Session session) {
        sessions.getOrDefault(userId, Set.of()).remove(session);
    }

    public Set<Session> getSessions(String userId) {
        return sessions.getOrDefault(userId, Set.of());
    }
}