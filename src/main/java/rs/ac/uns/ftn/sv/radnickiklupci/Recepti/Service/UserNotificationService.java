package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.UnreadNotificationCountDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.UserNotificationDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.NotificationType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.UserNotification;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.UserType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.UserNotificationRepository;

@Service
public class UserNotificationService {
    private final UserNotificationRepository notificationRepository;
    private final AccountRepository accountRepository;
    private final ApplicationEventPublisher eventPublisher;

    public UserNotificationService(
            UserNotificationRepository notificationRepository,
            AccountRepository accountRepository,
            ApplicationEventPublisher eventPublisher) {
        this.notificationRepository = notificationRepository;
        this.accountRepository = accountRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserNotificationDTO> list(
            String username,
            Pageable pageable) {
        Page<UserNotificationDTO> notifications = notificationRepository
                .findByRecipient_UsernameOrderByCreatedAtDesc(username, pageable)
                .map(UserNotificationDTO::from);

        return PageResponse.from(notifications);
    }

    @Transactional(readOnly = true)
    public UnreadNotificationCountDTO unreadCount(String username) {
        return new UnreadNotificationCountDTO(
                notificationRepository
                        .countByRecipient_UsernameAndReadAtIsNull(username));
    }

    @Transactional
    public UserNotificationDTO markAsRead(String username, Long notificationId) {
        UserNotification notification = findNotification(username, notificationId);

        notification.markAsRead();
        return UserNotificationDTO.from(
                notificationRepository.save(notification));
    }

    @Transactional
    public UserNotificationDTO markAsUnread(
            String username,
            Long notificationId) {
        UserNotification notification = findNotification(username, notificationId);

        notification.markAsUnread();
        return UserNotificationDTO.from(
                notificationRepository.save(notification));
    }

    @Transactional
    public UserNotificationDTO notifyUser(
            Account recipient,
            NotificationType type,
            String title,
            String message,
            String relatedEntityType,
            Long relatedEntityId) {
        UserNotification saved = notificationRepository.save(
                new UserNotification(
                        recipient,
                        type,
                        title,
                        message,
                        relatedEntityType,
                        relatedEntityId));
        UserNotificationDTO notification = UserNotificationDTO.from(saved);
        eventPublisher.publishEvent(new NotificationCreatedEvent(
                recipient.getUsername(), notification));
        return notification;
    }

    @Transactional
    public void notifyAdmins(
            NotificationType type,
            String title,
            String message,
            String relatedEntityType,
            Long relatedEntityId) {
        for (Account admin : accountRepository.findByUserType(UserType.ADMIN)) {
            UserNotification saved = notificationRepository.save(
                    new UserNotification(
                            admin,
                            type,
                            title,
                            message,
                            relatedEntityType,
                            relatedEntityId));
            eventPublisher.publishEvent(new NotificationCreatedEvent(
                    admin.getUsername(),
                    UserNotificationDTO.from(saved)));
        }
    }

    private UserNotification findNotification(String username, Long id) {
        return notificationRepository
                .findByIdAndRecipient_Username(id, username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification was not found."));
    }
}
