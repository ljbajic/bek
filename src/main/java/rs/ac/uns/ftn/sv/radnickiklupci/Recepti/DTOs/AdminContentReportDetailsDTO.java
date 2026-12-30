package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import java.time.LocalDateTime;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ContentReport;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ReportStatus;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ReportTargetType;

public record AdminContentReportDetailsDTO(
        Long id,
        ReportTargetType targetType,
        Long targetId,
        String targetUsername,
        String targetTitle,
        String reason,
        String reporterUsername,
        LocalDateTime createdAt,
        ReportStatus status,
        String decisionReason,
        LocalDateTime resolvedAt,
        String resolvedByUsername) {

    public static AdminContentReportDetailsDTO from(
            ContentReport report,
            String targetUsername,
            String targetTitle) {
        return new AdminContentReportDetailsDTO(
                report.getId(),
                report.getTargetType(),
                report.getTargetId(),
                targetUsername,
                targetTitle,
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