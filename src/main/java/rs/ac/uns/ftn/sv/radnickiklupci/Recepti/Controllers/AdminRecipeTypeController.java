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
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CatalogNameDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeTypeCreateDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeTypeDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeTypeKind;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.RecipeTypeService;

@RestController
@RequestMapping("/api/admin/recipe-types")
public class AdminRecipeTypeController {
	private final RecipeTypeService recipeTypeService;

	public AdminRecipeTypeController(RecipeTypeService recipeTypeService) {
		this.recipeTypeService = recipeTypeService;
	}

	@GetMapping
	public PageResponse<RecipeTypeDTO> list(
			@RequestParam RecipeTypeKind kind,
			@RequestParam(defaultValue = "") String search,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "name") String sort,
			@RequestParam(defaultValue = "asc") String direction) {
		return recipeTypeService.list(kind, search, page, size, sort, direction);
	}

	@PostMapping
	public ResponseEntity<RecipeTypeDTO> create(@Valid @RequestBody RecipeTypeCreateDTO dto) {
		return new ResponseEntity<>(recipeTypeService.create(dto), HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public RecipeTypeDTO update(@PathVariable Long id, @Valid @RequestBody CatalogNameDTO dto) {
		return recipeTypeService.update(id, dto);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		recipeTypeService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
