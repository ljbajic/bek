package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.time.Instant;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Exceptions.BadFormException;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CategoryRequestCreateDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CategoryRequestDecisionDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CategoryRequestDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.CategoryRequestStatus;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Ingredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.IngredientCategory;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.IngredientCategoryRequest;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.NotificationType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientCategoryRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientCategoryRequestRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientRepository;

@Service
public class IngredientCategoryRequestService {
	private static final int MAX_PAGE_SIZE = 100;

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
		Account account = findAccount(username);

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
				account.getUsername() + " proposed category \"" + name + "\" for ingredient \""
						+ ingredient.getName() + "\".",
				"INGREDIENT_CATEGORY_REQUEST",
				created.id());

		return created;
	}

	@Transactional(readOnly = true)
	public PageResponse<CategoryRequestDTO> listMine(String username, int page, int size) {
		Pageable pageable = PageRequest.of(
				Math.max(page, 0),
				Math.min(Math.max(size, 1), MAX_PAGE_SIZE));
		Page<CategoryRequestDTO> result = requestRepository
				.findByRequestedBy_UsernameOrderByCreatedAtDesc(username, pageable)
				.map(CategoryRequestDTO::from);
		return PageResponse.from(result);
	}

	@Transactional(readOnly = true)
	public PageResponse<CategoryRequestDTO> listAll(
			CategoryRequestStatus status,
			String search,
			int page,
			int size,
			String sort,
			String direction) {
		Pageable pageable = PageRequest.of(
				Math.max(page, 0),
				Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
				sortFor(sort, direction));
		String term = search == null ? "" : search.trim();

		Page<IngredientCategoryRequest> result;
		if (status == null) {
			result = term.isEmpty()
					? requestRepository.findAll(pageable)
					: requestRepository.search(term, pageable);
		} else {
			result = term.isEmpty()
					? requestRepository.findByStatus(status, pageable)
					: requestRepository.searchByStatus(status, term, pageable);
		}

		return PageResponse.from(result.map(CategoryRequestDTO::from));
	}

	@Transactional
	public CategoryRequestDTO decide(
			String adminUsername,
			Long requestId,
			CategoryRequestDecisionDTO dto) {
		IngredientCategoryRequest request = requestRepository.findById(requestId)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Category request was not found."));

		if (request.getStatus() != CategoryRequestStatus.PENDING) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"Only pending category requests can be decided.");
		}

		CategoryRequestStatus decision = dto.decision();
		if (decision != CategoryRequestStatus.ACCEPTED
				&& decision != CategoryRequestStatus.REJECTED
				&& decision != CategoryRequestStatus.ALTERNATIVE) {
			throw new BadFormException(
					"Validation failed",
					Map.of("decision", "invalid"));
		}

		Account admin = findAccount(adminUsername);
		IngredientCategory resolvedCategory = null;

		switch (decision) {
			case ACCEPTED -> {
				String name = request.getProposedName();
				if (ingredientCategoryRepository.existsByNameIgnoreCase(name)) {
					throw new BadFormException(
							"A category with this name already exists. Choose an alternative category or reject the request.",
							Map.of("name", "inUse"));
				}
				IngredientCategory category = ingredientCategoryRepository.save(
						new IngredientCategory(name));
				assignCategory(request.getIngredient(), category);
				resolvedCategory = category;
			}
			case ALTERNATIVE -> {
				if (dto.alternativeCategoryId() == null) {
					throw new BadFormException(
							"Validation failed",
							Map.of("alternativeCategoryId", "required"));
				}
				IngredientCategory category = ingredientCategoryRepository
						.findById(dto.alternativeCategoryId())
						.orElseThrow(() -> new BadFormException(
								"Selected alternative category was not found.",
								Map.of("alternativeCategoryId", "notFound")));
				assignCategory(request.getIngredient(), category);
				resolvedCategory = category;
			}
			case REJECTED -> {
				// No category is created or assigned.
			}
			default -> throw new BadFormException(
					"Validation failed",
					Map.of("decision", "invalid"));
		}

		request.setStatus(decision);
		request.setResolvedBy(admin);
		request.setResolvedAt(Instant.now());
		request.setResolvedCategory(resolvedCategory);
		request.setAdminNote(normalizeDescription(dto.note()));

		CategoryRequestDTO result = CategoryRequestDTO.from(
				requestRepository.save(request));

		notifyRequester(request, decision, resolvedCategory);

		return result;
	}

	private void assignCategory(Ingredient ingredient, IngredientCategory category) {
		ingredient.setCategory(category);
		ingredientRepository.save(ingredient);
	}

	private void notifyRequester(
			IngredientCategoryRequest request,
			CategoryRequestStatus decision,
			IngredientCategory resolvedCategory) {
		String title;
		StringBuilder message = new StringBuilder();

		switch (decision) {
			case ACCEPTED -> {
				title = "Category request accepted";
				message.append("Your request for category \"")
						.append(request.getProposedName())
						.append("\" (ingredient \"")
						.append(request.getIngredient().getName())
						.append("\") was accepted and the category has been created.");
			}
			case REJECTED -> {
				title = "Category request rejected";
				message.append("Your request for category \"")
						.append(request.getProposedName())
						.append("\" (ingredient \"")
						.append(request.getIngredient().getName())
						.append("\") was rejected.");
			}
			case ALTERNATIVE -> {
				title = "Alternative category suggested";
				message.append("For your request for category \"")
						.append(request.getProposedName())
						.append("\" (ingredient \"")
						.append(request.getIngredient().getName())
						.append("\"), the administrator suggested category \"")
						.append(resolvedCategory.getName())
						.append("\" instead.");
			}
			default -> {
				return;
			}
		}

		if (resolvedCategory != null && decision != CategoryRequestStatus.ALTERNATIVE) {
			message.append(" Resolved category: \"").append(resolvedCategory.getName()).append("\".");
		}
		if (request.getAdminNote() != null) {
			message.append(" Note: ").append(request.getAdminNote());
		}

		notificationService.notifyUser(
				request.getRequestedBy(),
				NotificationType.CATEGORY_REQUEST_RESOLVED,
				title,
				message.toString(),
				"INGREDIENT_CATEGORY_REQUEST",
				request.getId());
	}

	private Sort sortFor(String sort, String direction) {
		String property = switch (sort == null ? "" : sort.trim()) {
			case "name", "proposedName" -> "proposedName";
			case "status" -> "status";
			default -> "createdAt";
		};
		Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction)
				? Sort.Direction.ASC
				: Sort.Direction.DESC;
		return Sort.by(sortDirection, property);
	}

	private Account findAccount(String username) {
		return accountRepository.findByUsername(username)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.UNAUTHORIZED,
						"Authenticated account was not found."));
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
