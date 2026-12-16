package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ContentReport;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ReportStatus;

public interface ContentReportRepository
        extends JpaRepository<ContentReport, Long> {

    Page<ContentReport> findByReporter_UsernameOrderByCreatedAtDesc(
            String username,
            Pageable pageable);

    Page<ContentReport> findByStatusOrderByCreatedAtDesc(
            ReportStatus status,
            Pageable pageable);
}