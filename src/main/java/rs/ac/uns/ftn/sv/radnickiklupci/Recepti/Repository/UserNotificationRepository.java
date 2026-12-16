package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.UserNotification;

public interface UserNotificationRepository
        extends JpaRepository<UserNotification, Long> {

    Page<UserNotification> findByRecipient_UsernameOrderByCreatedAtDesc(
            String username,
            Pageable pageable);

    Optional<UserNotification> findByIdAndRecipient_Username(
            Long id,
            String username);

    long countByRecipient_UsernameAndReadAtIsNull(String username);
}
