package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CatalogNameDTO(
		@NotBlank(message = "required")
		@Size(max = 80, message = "maxlength")
		String name) {}
