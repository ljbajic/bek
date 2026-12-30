package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.WebSocket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {
    private final NotificationWebSocketRegistry registry;

    public NotificationWebSocketHandler(NotificationWebSocketRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session)
            throws Exception {
        Object username = session.getAttributes().get(
                NotificationWebSocketRegistry.USERNAME_ATTRIBUTE);
        if (username instanceof String value) {
            registry.register(value, session);
        } else {
            session.close(CloseStatus.POLICY_VIOLATION);
        }
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status) {
        registry.unregister(session);
    }

    @Override
    public void handleTransportError(
            WebSocketSession session,
            Throwable exception) throws Exception {
        registry.unregister(session);
        if (session.isOpen()) {
            session.close(CloseStatus.SERVER_ERROR);
        }
    }

    @Override
    protected void handleTextMessage(
            WebSocketSession session,
            TextMessage message) {
        // Clients only consume notifications; incoming messages are ignored.
    }
}
