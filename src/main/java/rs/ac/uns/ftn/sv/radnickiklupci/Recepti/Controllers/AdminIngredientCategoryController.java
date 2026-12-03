package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CatalogItemDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CatalogNameDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.IngredientCategoryService;

@RestController
@RequestMapping("/api/admin/ingredient-categories")
public class AdminIngredientCategoryController {
	private final IngredientCategoryService ingredientCategoryService;

	public AdminIngredientCategoryController(IngredientCategoryService ingredientCategoryService) {
		this.ingredientCategoryService = ingredientCategoryService;
	}

	@GetMapping
	public PageResponse<CatalogItemDTO> list(
			@RequestParam(defaultValue = "") String search,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "name") String sort,
			@RequestParam(defaultValue = "asc") String direction) {
		return ingredientCategoryService.list(search, page, size, sort, direction);
	}

	@PostMapping
	public ResponseEntity<CatalogItemDTO> create(@Valid @RequestBody CatalogNameDTO dto) {
		return new ResponseEntity<>(ingredientCategoryService.create(dto), HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public CatalogItemDTO update(@PathVariable Long id, @Valid @RequestBody CatalogNameDTO dto) {
		return ingredientCategoryService.update(id, dto);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		ingredientCategoryService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
