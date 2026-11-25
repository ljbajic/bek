package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginDTO(
		@NotBlank(message = "required")
		@Email(message = "email")
		String email,
		@NotBlank(message = "required")
		String password) {}
