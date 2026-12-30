package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.validation.Valid;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.ChangePasswordDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.LoginDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RegisterDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.UserResponseDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.AuthService;

@Controller
@RequestMapping("/api/auth")
public class AuthController {
	@Autowired
	AuthService authService;
	
	@PostMapping("/register")
	public ResponseEntity<UserResponseDTO> Register(@Valid @RequestBody RegisterDTO rdto) {
		return new ResponseEntity<UserResponseDTO>(authService.Register(rdto), HttpStatus.CREATED);
	}
	
	@PostMapping("/login")
	public ResponseEntity<UserResponseDTO> Login(@Valid @RequestBody LoginDTO ldto) {
		return new ResponseEntity<UserResponseDTO>(authService.Login(ldto), HttpStatus.ACCEPTED);
	}
	
	@PostMapping("/changePassword")
	public ResponseEntity<Void> ChangePassword(@Valid @RequestBody ChangePasswordDTO cpdto, Authentication auth) {
		authService.changePassword(auth.getName(), cpdto);
		return ResponseEntity.ok().build();
	}
	
	@PostMapping("/forgotPassword")
	public ResponseEntity<Void> ForgotPassword(@RequestBody String email) {
		authService.forgotPassword(email);
		return ResponseEntity.ok().build();
	}
}
