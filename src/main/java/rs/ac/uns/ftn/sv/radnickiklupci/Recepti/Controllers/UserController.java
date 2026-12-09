package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PublicUserResponseDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.UserService;

@Controller
@RequestMapping("/api/users")
public class UserController {
	@Autowired
	UserService userService;
	
	@GetMapping("/{username}")
	public ResponseEntity<PublicUserResponseDTO> viewAccount(@PathVariable String username, Authentication auth) {
		PublicUserResponseDTO response = userService.getAccount(username, auth.getName() == username);
		
		if (response == null) {
			return new ResponseEntity<PublicUserResponseDTO>(HttpStatus.NOT_FOUND);
		}
		
		return new ResponseEntity<PublicUserResponseDTO>(response, HttpStatus.OK);
	}
}
