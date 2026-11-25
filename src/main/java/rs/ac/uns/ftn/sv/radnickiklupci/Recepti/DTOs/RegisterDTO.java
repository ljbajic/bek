package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class RegisterDTO {
	@NotBlank(message = "required")
	@Email(message = "email")
	public String email;
	@NotBlank(message = "required")
	@Length(min=3, message="minlength")
	@Length(max=30, message="maxlength")
	@Pattern(regexp="^[a-zA-Z0-9_]*$", message="pattern")
	public String username;
	@NotBlank(message="required")
	@Length(min=6, message="minlength")
	public String password;
}
