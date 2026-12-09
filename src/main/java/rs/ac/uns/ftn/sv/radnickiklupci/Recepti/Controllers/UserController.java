package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import java.net.MalformedURLException;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PublicUserResponseDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.FileStorageService;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.UserService;

@Controller
@RequestMapping("/api/users")
public class UserController {
	@Autowired UserService userService;
	
	@GetMapping("/{username}")
	public ResponseEntity<PublicUserResponseDTO> getAccount(@PathVariable String username, Authentication auth) {
		PublicUserResponseDTO response = userService.getAccount(username, auth.getName() == username);
		
		if (response == null) {
			return new ResponseEntity<PublicUserResponseDTO>(HttpStatus.NOT_FOUND);
		}
		
		return new ResponseEntity<PublicUserResponseDTO>(response, HttpStatus.OK);
	}
	
	@PostMapping("/{username}")
    @PreAuthorize("#username == authentication.name")
	public ResponseEntity<Account> editAccount(@PathVariable String username, @RequestBody Account user, Authentication authentication) {
		if (!authentication.getName().equals(username)) {
			return new ResponseEntity<Account>(HttpStatus.UNAUTHORIZED);
		}
		
		user = userService.editAccount(user);
		if (user != null) {
			return ResponseEntity.ok(user);
		}
		return ResponseEntity.internalServerError().build();
	}
	
	@GetMapping(value="/{username}/profilePicture")
	public ResponseEntity<Resource> getProfilePicture(@PathVariable String username) {
	    try {
	    	Resource resource = userService.getProfilePicture(username);
	    	MediaType type = MediaTypeFactory.getMediaType(resource)
	    			.orElse(MediaType.APPLICATION_OCTET_STREAM);
	    	return ResponseEntity.ok()
	    			.cacheControl(CacheControl.maxAge(Duration.ofMinutes(10)))
	    			.contentType(type)
	    			.body(resource);
		} catch (MalformedURLException e) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}
	
	@PostMapping(value="/{username}/profilePicture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@PreAuthorize("#username == authentication.name")
	public ResponseEntity<String> uploadProfilePicture(@PathVariable String username, @RequestParam("file") MultipartFile file, Authentication authentication) {
		if (!authentication.getName().equals(username)) {
			return new ResponseEntity<String>(HttpStatus.UNAUTHORIZED);
		}
		
		if (userService.setProfilePicture(username, file)) {
			return new ResponseEntity<String>(HttpStatus.CREATED);
		}
		
		return new ResponseEntity<String>(HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	@DeleteMapping("/{username}/profilePicture")
	@PreAuthorize("#username == authentication.name")
	public ResponseEntity<String> removeProfilePicture(@PathVariable String username, Authentication authentication) {
		if (!authentication.getName().equals(username)) {
			return new ResponseEntity<String>(HttpStatus.UNAUTHORIZED);
		}
		
		userService.removeProfilePicture(username);
		
		return new ResponseEntity<String>(HttpStatus.NO_CONTENT);
	}
}
