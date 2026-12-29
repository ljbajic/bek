package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.UserNotificationDTO;

public record NotificationCreatedEvent(
        String recipientUsername,
        UserNotificationDTO notification) {}
