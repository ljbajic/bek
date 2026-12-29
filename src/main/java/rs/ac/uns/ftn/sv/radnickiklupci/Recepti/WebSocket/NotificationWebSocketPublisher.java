package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.WebSocket;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.NotificationCreatedEvent;

@Component
public class NotificationWebSocketPublisher {
    private final NotificationWebSocketRegistry registry;

    public NotificationWebSocketPublisher(NotificationWebSocketRegistry registry) {
        this.registry = registry;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onNotificationCreated(NotificationCreatedEvent event) {
        registry.sendToUser(
                event.recipientUsername(),
                event.notification());
    }
}
