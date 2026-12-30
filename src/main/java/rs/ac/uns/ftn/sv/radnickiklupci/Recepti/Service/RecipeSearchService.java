package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeSearchRequest;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeSearchResult;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.PantryRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.RecipeRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.RecipeRepository.MissingIngredientCount;

@Service
public class RecipeSearchService {
    private final RecipeRepository recipeRepository;
    private final PantryRepository pantryRepository;

    public RecipeSearchService(
            RecipeRepository recipeRepository,
            PantryRepository pantryRepository) {
        this.recipeRepository = recipeRepository;
        this.pantryRepository = pantryRepository;
    }

    public PageResponse<RecipeSearchResult> search(
            RecipeSearchRequest request,
            Account account,
            Pageable pageable) {

        validate(request);

        Set<Long> availableIds = switch (request.ingredientSource() == null
                ? RecipeSearchRequest.IngredientSource.NONE
                : request.ingredientSource()) {
            case NONE -> Set.of();
            case MANUAL -> request.manualIngredientIds() == null
                    ? Set.of()
                    : request.manualIngredientIds();
            case PANTRY -> {
                if (account == null) {
                    throw new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED,
                            "Login is required to search your pantry");
                }
                yield pantryRepository.findIngredientIdsByAccountId(account.getId());
            }
        };

        Pageable effectivePageable = pageable;
        if (pageable.getSort().isUnsorted()) {
            effectivePageable = PageRequest.of(
                    pageable.getPageNumber(),
                    Math.min(pageable.getPageSize(), 100),
                    Sort.by(Sort.Direction.ASC, "title"));
        }

        Page<Recipe> recipes = recipeRepository.findAll(
                RecipeSearchSpecification.from(request, availableIds),
                effectivePageable);

        boolean checkingIngredients =
                request.ingredientSource() != null
                        && request.ingredientSource()
                                != RecipeSearchRequest.IngredientSource.NONE;

        Map<Long, Long> missingCounts = checkingIngredients
                ? loadMissingCounts(recipes, availableIds)
                : Map.of();

        return PageResponse.from(recipes.map(recipe -> {
            Long missing = checkingIngredients
                    ? missingCounts.getOrDefault(recipe.getId(), 0L)
                    : null;

            return new RecipeSearchResult(
                    recipe.getId(),
                    recipe.getTitle(),
                    recipe.getRecipeImage(),
                    recipe.getRating(),
                    missing,
                    missing == null ? null : missing == 0);
        }));
    }

    private Map<Long, Long> loadMissingCounts(
            Page<Recipe> recipes,
            Set<Long> availableIds) {

        Collection<Long> recipeIds = recipes.getContent().stream()
                .map(Recipe::getId)
                .toList();

        if (recipeIds.isEmpty()) {
            return Map.of();
        }

        var counts = availableIds.isEmpty()
                ? recipeRepository.countAllIngredients(recipeIds)
                : recipeRepository.countMissingIngredients(recipeIds, availableIds);

        return counts.stream().collect(Collectors.toMap(
                MissingIngredientCount::getRecipeId,
                MissingIngredientCount::getMissingCount,
                (left, right) -> left));
    }

    public List<RecipeSearchResult> getPopularRecipes() {
        return recipeRepository.findTop5ByOrderByRatingDesc()
                .stream()
                .map(this::toSearchResult)
                .toList();
    }

    public List<RecipeSearchResult> getNewestRecipes() {
        return recipeRepository.findTop5ByOrderByCreationDateDesc()
                .stream()
                .map(this::toSearchResult)
                .toList();
    }
        
    private RecipeSearchResult toSearchResult(Recipe recipe) {
        return new RecipeSearchResult(
                recipe.getId(),
                recipe.getTitle(),
                recipe.getRecipeImage(),
                recipe.getRating(),
                null,
                null);
    }

    private void validate(RecipeSearchRequest request) {
        if (request.maxMissingIngredients() != null
                && request.maxMissingIngredients() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "maxMissingIngredients must be zero or greater");
        }

        if (request.ingredientSource() != null
                && request.ingredientSource()
                        != RecipeSearchRequest.IngredientSource.NONE
                && request.maxMissingIngredients() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "maxMissingIngredients is required for ingredient search");
        }

        Integer min = request.minPreparationTime() == null
                ? null
                : request.minPreparationTime().toMinutes();
        Integer max = request.maxPreparationTime() == null
                ? null
                : request.maxPreparationTime().toMinutes();

        if (min != null && max != null && min > max) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum preparation time cannot exceed maximum");
        }
    }
}
