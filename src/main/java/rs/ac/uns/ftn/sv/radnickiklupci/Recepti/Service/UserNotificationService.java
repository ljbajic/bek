package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.UserNotificationDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.UserNotification;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.UserNotificationRepository;

@Service
public class UserNotificationService {
    private final UserNotificationRepository notificationRepository;

    public UserNotificationService(
            UserNotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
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

    @Transactional
    public UserNotificationDTO markAsRead(String username, Long notificationId) {
        UserNotification notification = notificationRepository
                .findByIdAndRecipient_Username(notificationId, username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification was not found."));

        notification.markAsRead();
        return UserNotificationDTO.from(
                notificationRepository.save(notification));
    }
}
