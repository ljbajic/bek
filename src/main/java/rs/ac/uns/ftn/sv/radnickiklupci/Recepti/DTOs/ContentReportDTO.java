package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import java.time.LocalDateTime;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ContentReport;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ReportStatus;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ReportTargetType;

public record ContentReportDTO(
        Long id,
        ReportTargetType targetType,
        Long targetId,
        String reason,
        String reporterUsername,
        LocalDateTime createdAt,
        ReportStatus status,
        String decisionReason,
        LocalDateTime resolvedAt,
        String resolvedByUsername) {

    public static ContentReportDTO from(ContentReport report) {
        return new ContentReportDTO(
                report.getId(),
                report.getTargetType(),
                report.getTargetId(),
                report.getReason(),
                report.getReporter().getUsername(),
                report.getCreatedAt(),
                report.getStatus(),
                report.getDecisionReason(),
                report.getResolvedAt(),
                report.getResolvedBy() == null
                        ? null
                        : report.getResolvedBy().getUsername());
    }
}