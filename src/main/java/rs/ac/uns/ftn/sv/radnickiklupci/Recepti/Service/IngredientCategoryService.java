package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Exceptions.BadFormException;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CatalogItemDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CatalogNameDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.IngredientCategory;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientCategoryRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Util.PageableFactory;

@Service
public class IngredientCategoryService {
	private final IngredientCategoryRepository ingredientCategoryRepository;

	public IngredientCategoryService(IngredientCategoryRepository ingredientCategoryRepository) {
		this.ingredientCategoryRepository = ingredientCategoryRepository;
	}

	public PageResponse<CatalogItemDTO> list(
			String search,
			int page,
			int size,
			String sort,
			String direction) {
		Pageable pageable = PageableFactory.of(page, size, sort, direction);
		String term = search == null ? "" : search.trim();
		Page<IngredientCategory> result = term.isEmpty()
				? ingredientCategoryRepository.findAll(pageable)
				: ingredientCategoryRepository.findByNameContainingIgnoreCase(term, pageable);
		return PageResponse.from(result.map(CatalogItemDTO::from));
	}

	public CatalogItemDTO create(CatalogNameDTO dto) {
		String name = normalize(dto.name());
		ensureUnique(name, null);

		IngredientCategory category = new IngredientCategory(name);
		return CatalogItemDTO.from(ingredientCategoryRepository.save(category));
	}

	public CatalogItemDTO update(Long id, CatalogNameDTO dto) {
		IngredientCategory category = find(id);
		String name = normalize(dto.name());
		ensureUnique(name, id);

		category.setName(name);
		return CatalogItemDTO.from(ingredientCategoryRepository.save(category));
	}

	public void delete(Long id) {
		ingredientCategoryRepository.delete(find(id));
	}

	private IngredientCategory find(Long id) {
		return ingredientCategoryRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Ingredient category not found."));
	}

	private void ensureUnique(String name, Long id) {
		boolean exists = id == null
				? ingredientCategoryRepository.existsByNameIgnoreCase(name)
				: ingredientCategoryRepository.existsByNameIgnoreCaseAndIdNot(name, id);
		if (exists) {
			throw new BadFormException("Validation failed", Map.of("name", "inUse"));
		}
	}

	private String normalize(String name) {
		String normalized = name == null ? "" : name.trim().replaceAll("\\s+", " ");
		if (normalized.isEmpty()) {
			throw new BadFormException("Validation failed", Map.of("name", "required"));
		}
		return normalized;
	}
}
