package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import java.time.LocalDateTime;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.NotificationType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.UserNotification;

public record UserNotificationDTO(
        Long id,
        NotificationType type,
        String title,
        String message,
        LocalDateTime createdAt,
        LocalDateTime readAt,
        String relatedEntityType,
        Long relatedEntityId) {

    public static UserNotificationDTO from(UserNotification notification) {
        return new UserNotificationDTO(
                notification.getId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getCreatedAt(),
                notification.getReadAt(),
                notification.getRelatedEntityType(),
                notification.getRelatedEntityId());
    }
}
