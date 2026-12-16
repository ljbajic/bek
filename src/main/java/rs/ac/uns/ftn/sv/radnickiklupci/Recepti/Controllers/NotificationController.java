package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.UnreadNotificationCountDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.UserNotificationDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.UserNotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private static final int MAX_PAGE_SIZE = 100;

    private final UserNotificationService notificationService;

    public NotificationController(
            UserNotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public PageResponse<UserNotificationDTO> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE));

        return notificationService.list(
                authenticatedUsername(authentication), pageable);
    }

    @GetMapping("/unread-count")
    public UnreadNotificationCountDTO unreadCount(
            Authentication authentication) {
        return notificationService.unreadCount(
                authenticatedUsername(authentication));
    }

    @PatchMapping("/{notificationId}/read")
    public UserNotificationDTO markAsRead(
            @PathVariable Long notificationId,
            Authentication authentication) {
        return notificationService.markAsRead(
                authenticatedUsername(authentication), notificationId);
    }

    @PatchMapping("/{notificationId}/unread")
    public UserNotificationDTO markAsUnread(
            @PathVariable Long notificationId,
            Authentication authentication) {
        return notificationService.markAsUnread(
                authenticatedUsername(authentication), notificationId);
    }

    private String authenticatedUsername(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Login is required to access notifications.");
        }

        return authentication.getName();
    }
}