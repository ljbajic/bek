package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeTypeKind;

public record RecipeTypeCreateDTO(
		@NotBlank(message = "required")
		@Size(max = 80, message = "maxlength")
		String name,
		@NotNull(message = "required")
		RecipeTypeKind kind) {}
