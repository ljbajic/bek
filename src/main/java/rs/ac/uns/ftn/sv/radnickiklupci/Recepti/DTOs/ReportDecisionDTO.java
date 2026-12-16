package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import jakarta.validation.constraints.NotNull;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ReportStatus;

public record ReportDecisionDTO(@NotNull ReportStatus status) {}
