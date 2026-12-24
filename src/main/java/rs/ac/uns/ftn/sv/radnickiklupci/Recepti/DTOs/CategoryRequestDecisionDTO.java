package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.CategoryRequestStatus;

public record CategoryRequestDecisionDTO(
		@NotNull(message = "required")
		CategoryRequestStatus decision,
		@Size(max = 500, message = "maxlength")
		String note,
		Long alternativeCategoryId) {}
