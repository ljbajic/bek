package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import jakarta.validation.Valid;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CategoryRequestDecisionDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CategoryRequestDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.CategoryRequestStatus;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.IngredientCategoryRequestService;

@RestController
@RequestMapping("/api/admin/ingredient-category-requests")
public class AdminIngredientCategoryRequestController {
	private final IngredientCategoryRequestService requestService;

	public AdminIngredientCategoryRequestController(
			IngredientCategoryRequestService requestService) {
		this.requestService = requestService;
	}

	@GetMapping
	public PageResponse<CategoryRequestDTO> list(
			@RequestParam(required = false) CategoryRequestStatus status,
			@RequestParam(defaultValue = "") String search,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "createdAt") String sort,
			@RequestParam(defaultValue = "desc") String direction) {
		return requestService.listAll(status, search, page, size, sort, direction);
	}

	@PatchMapping("/{requestId}/decision")
	public CategoryRequestDTO decide(
			@PathVariable Long requestId,
			@Valid @RequestBody CategoryRequestDecisionDTO dto,
			Authentication authentication) {
		if (authentication == null
				|| !authentication.isAuthenticated()
				|| "anonymousUser".equals(authentication.getPrincipal())) {
			throw new ResponseStatusException(
					HttpStatus.UNAUTHORIZED,
					"Login is required to decide category requests.");
		}

		return requestService.decide(authentication.getName(), requestId, dto);
	}
}
