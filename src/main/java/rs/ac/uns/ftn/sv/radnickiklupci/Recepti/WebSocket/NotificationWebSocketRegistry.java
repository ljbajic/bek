package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.WebSocket;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.UserNotificationDTO;
import tools.jackson.databind.ObjectMapper;

@Component
public class NotificationWebSocketRegistry {
    public static final String USERNAME_ATTRIBUTE = "notificationUsername";

    private static final Logger log = LoggerFactory.getLogger(
            NotificationWebSocketRegistry.class);

    private final Map<String, Set<WebSocketSession>> sessionsByUsername =
            new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public NotificationWebSocketRegistry(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void register(String username, WebSocketSession session) {
        sessionsByUsername
                .computeIfAbsent(username, key -> ConcurrentHashMap.newKeySet())
                .add(session);
    }

    public void unregister(WebSocketSession session) {
        Object username = session.getAttributes().get(USERNAME_ATTRIBUTE);
        if (!(username instanceof String value)) {
            return;
        }

        sessionsByUsername.computeIfPresent(value, (key, sessions) -> {
            sessions.remove(session);
            return sessions.isEmpty() ? null : sessions;
        });
    }

    public void sendToUser(
            String username,
            UserNotificationDTO notification) {
        Set<WebSocketSession> sessions = sessionsByUsername.get(username);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        String payload;
        try {
            payload = objectMapper.writeValueAsString(notification);
        } catch (Exception exception) {
            log.warn("Could not serialize notification for WebSocket delivery.",
                    exception);
            return;
        }

        for (WebSocketSession session : List.copyOf(sessions)) {
            send(session, payload);
        }
    }

    private void send(WebSocketSession session, String payload) {
        if (!session.isOpen()) {
            unregister(session);
            return;
        }

        try {
            synchronized (session) {
                session.sendMessage(new TextMessage(payload));
            }
        } catch (Exception exception) {
            unregister(session);
            try {
                session.close(CloseStatus.SERVER_ERROR);
            } catch (Exception ignored) {
                // The session is already unusable.
            }
        }
    }
}
