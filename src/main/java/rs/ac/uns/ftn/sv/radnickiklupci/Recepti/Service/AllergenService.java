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
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Allergen;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AllergenRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Util.PageableFactory;

@Service
public class AllergenService {
	private final AllergenRepository allergenRepository;

	public AllergenService(AllergenRepository allergenRepository) {
		this.allergenRepository = allergenRepository;
	}

	public PageResponse<CatalogItemDTO> list(
			String search,
			int page,
			int size,
			String sort,
			String direction) {
		Pageable pageable = PageableFactory.of(page, size, sort, direction);
		String term = search == null ? "" : search.trim();
		Page<Allergen> result = term.isEmpty()
				? allergenRepository.findAll(pageable)
				: allergenRepository.findByNameContainingIgnoreCase(term, pageable);
		return PageResponse.from(result.map(CatalogItemDTO::from));
	}

	public CatalogItemDTO create(CatalogNameDTO dto) {
		String name = normalize(dto.name());
		ensureUnique(name, null);

		Allergen allergen = new Allergen(name);
		return CatalogItemDTO.from(allergenRepository.save(allergen));
	}

	public CatalogItemDTO update(Long id, CatalogNameDTO dto) {
		Allergen allergen = find(id);
		String name = normalize(dto.name());
		ensureUnique(name, id);

		allergen.setName(name);
		return CatalogItemDTO.from(allergenRepository.save(allergen));
	}

	public void delete(Long id) {
		allergenRepository.delete(find(id));
	}

	private Allergen find(Long id) {
		return allergenRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Allergen not found."));
	}

	private void ensureUnique(String name, Long id) {
		boolean exists = id == null
				? allergenRepository.existsByNameIgnoreCase(name)
				: allergenRepository.existsByNameIgnoreCaseAndIdNot(name, id);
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
