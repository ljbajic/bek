package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Exceptions.BadFormException;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CategoryRequestCreateDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CategoryRequestDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Ingredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.IngredientCategoryRequest;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.NotificationType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientCategoryRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientCategoryRequestRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientRepository;

@Service
public class IngredientCategoryRequestService {
	private final IngredientCategoryRequestRepository requestRepository;
	private final IngredientRepository ingredientRepository;
	private final IngredientCategoryRepository ingredientCategoryRepository;
	private final AccountRepository accountRepository;
	private final UserNotificationService notificationService;

	public IngredientCategoryRequestService(
			IngredientCategoryRequestRepository requestRepository,
			IngredientRepository ingredientRepository,
			IngredientCategoryRepository ingredientCategoryRepository,
			AccountRepository accountRepository,
			UserNotificationService notificationService) {
		this.requestRepository = requestRepository;
		this.ingredientRepository = ingredientRepository;
		this.ingredientCategoryRepository = ingredientCategoryRepository;
		this.accountRepository = accountRepository;
		this.notificationService = notificationService;
	}

	@Transactional
	public CategoryRequestDTO create(String username, CategoryRequestCreateDTO dto) {
		Account account = accountRepository.findByUsername(username)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.UNAUTHORIZED,
						"Authenticated account was not found."));

		Ingredient ingredient = ingredientRepository.findById(dto.ingredientId())
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Ingredient was not found."));

		String name = normalizeName(dto.name());
		if (ingredientCategoryRepository.existsByNameIgnoreCase(name)) {
			throw new BadFormException("Validation failed", Map.of("name", "inUse"));
		}

		IngredientCategoryRequest request = new IngredientCategoryRequest(
				name,
				normalizeDescription(dto.description()),
				ingredient,
				account,
				Instant.now());

		CategoryRequestDTO created = CategoryRequestDTO.from(
				requestRepository.save(request));

		notificationService.notifyAdmins(
				NotificationType.CATEGORY_REQUEST_CREATED,
				"New ingredient category request",
				account.getUsername() + " proposed category \"" + name + "\".",
				"INGREDIENT_CATEGORY_REQUEST",
				created.id());

		return created;
	}

	private String normalizeName(String name) {
		String normalized = name == null ? "" : name.trim().replaceAll("\\s+", " ");
		if (normalized.isEmpty()) {
			throw new BadFormException("Validation failed", Map.of("name", "required"));
		}
		return normalized;
	}

	private String normalizeDescription(String description) {
		if (description == null) {
			return null;
		}
		String normalized = description.trim();
		return normalized.isEmpty() ? null : normalized;
	}
}
