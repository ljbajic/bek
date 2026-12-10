package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryRequestCreateDTO(
		@NotBlank(message = "required")
		@Size(max = 80, message = "maxlength")
		String name,
		@Size(max = 500, message = "maxlength")
		String description,
		@NotNull(message = "required")
		Long ingredientId) {}
