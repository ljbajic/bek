package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Exceptions.BadFormException;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CatalogNameDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeTypeCreateDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeTypeDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeTypeKind;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.RecipeTypeRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Util.PageableFactory;

@Service
public class RecipeTypeService {
	private final RecipeTypeRepository recipeTypeRepository;

	public RecipeTypeService(RecipeTypeRepository recipeTypeRepository) {
		this.recipeTypeRepository = recipeTypeRepository;
	}

	public PageResponse<RecipeTypeDTO> list(
			RecipeTypeKind kind,
			String search,
			int page,
			int size,
			String sort,
			String direction) {
		Pageable pageable = PageableFactory.of(page, size, sort, direction);
		String term = search == null ? "" : search.trim();
		Page<RecipeType> result = term.isEmpty()
				? recipeTypeRepository.findByKind(kind, pageable)
				: recipeTypeRepository.findByKindAndNameContainingIgnoreCase(kind, term, pageable);
		return PageResponse.from(result.map(RecipeTypeDTO::from));
	}

	public RecipeTypeDTO create(RecipeTypeCreateDTO dto) {
		String name = normalize(dto.name());
		ensureUnique(dto.kind(), name, null);

		RecipeType recipeType = new RecipeType(dto.kind(), name);
		return RecipeTypeDTO.from(recipeTypeRepository.save(recipeType));
	}

	public RecipeTypeDTO update(Long id, CatalogNameDTO dto) {
		RecipeType recipeType = find(id);
		String name = normalize(dto.name());
		ensureUnique(recipeType.getKind(), name, id);

		recipeType.setName(name);
		return RecipeTypeDTO.from(recipeTypeRepository.save(recipeType));
	}

	public void delete(Long id) {
		recipeTypeRepository.delete(find(id));
	}

	private RecipeType find(Long id) {
		return recipeTypeRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe type not found."));
	}

	private void ensureUnique(RecipeTypeKind kind, String name, Long id) {
		boolean exists = id == null
				? recipeTypeRepository.existsByKindAndNameIgnoreCase(kind, name)
				: recipeTypeRepository.existsByKindAndNameIgnoreCaseAndIdNot(kind, name, id);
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
