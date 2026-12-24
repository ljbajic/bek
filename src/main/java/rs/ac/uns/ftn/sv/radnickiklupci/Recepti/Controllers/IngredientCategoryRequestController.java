package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CategoryRequestCreateDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CategoryRequestDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.IngredientCategoryRequestService;

@RestController
@RequestMapping("/api/ingredient-category-requests")
public class IngredientCategoryRequestController {
	private static final int MAX_PAGE_SIZE = 100;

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

	@GetMapping("/mine")
	public PageResponse<CategoryRequestDTO> listMine(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			Authentication authentication) {
		return requestService.listMine(
				authenticatedUsername(authentication), page, size);
	}

	private String authenticatedUsername(Authentication authentication) {
		if (authentication == null
				|| !authentication.isAuthenticated()
				|| "anonymousUser".equals(authentication.getPrincipal())) {
			throw new ResponseStatusException(
					HttpStatus.UNAUTHORIZED,
					"Login is required to access category requests.");
		}

		return authentication.getName();
	}
}
