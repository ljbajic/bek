package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CategoryRequestCreateDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CategoryRequestDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.IngredientCategoryRequestService;

@RestController
@RequestMapping("/api/ingredient-category-requests")
public class IngredientCategoryRequestController {
	private final IngredientCategoryRequestService requestService;

	public IngredientCategoryRequestController(
			IngredientCategoryRequestService requestService) {
		this.requestService = requestService;
	}

	@PostMapping
	public ResponseEntity<CategoryRequestDTO> create(
			@Valid @RequestBody CategoryRequestCreateDTO dto,
			Authentication authentication) {
		CategoryRequestDTO created = requestService.create(
				authenticatedUsername(authentication), dto);
		return new ResponseEntity<>(created, HttpStatus.CREATED);
	}

	private String authenticatedUsername(Authentication authentication) {
		if (authentication == null
				|| !authentication.isAuthenticated()
				|| "anonymousUser".equals(authentication.getPrincipal())) {
			throw new ResponseStatusException(
					HttpStatus.UNAUTHORIZED,
					"Login is required to request a category.");
		}

		return authentication.getName();
	}
}
