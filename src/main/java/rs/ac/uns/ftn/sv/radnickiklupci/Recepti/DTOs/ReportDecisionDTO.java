package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ReportStatus;

public record ReportDecisionDTO(
        @NotNull ReportStatus status,
        @Size(max = 500) String decisionReason) {}