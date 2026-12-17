package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import org.hibernate.validator.constraints.Length;

public record ChangePasswordDTO(
		String currentPassword,
		@Length(min=6, message="minlength")
		String newPassword) {}