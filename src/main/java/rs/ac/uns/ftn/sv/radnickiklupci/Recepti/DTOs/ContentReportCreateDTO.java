package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.ReportTargetType;

public record ContentReportCreateDTO(
        @NotNull ReportTargetType targetType,
        @NotNull @Positive Long targetId,
        @NotBlank @Size(max = 1000) String reason) {}