package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeOriginGroupDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeRegionGroupDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeSummaryDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeOrigin;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.RecipeRepository;

@Service
public class RecipeOriginGroupService {
	private static final String UNSPECIFIED = "Unspecified";

	private final RecipeRepository recipeRepository;

	public RecipeOriginGroupService(RecipeRepository recipeRepository) {
		this.recipeRepository = recipeRepository;
	}

	@Transactional(readOnly = true)
	public List<RecipeOriginGroupDTO> grouped(String country, String region) {
		Map<String, Map<String, List<Recipe>>> byCountry =
				new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

		for (Recipe recipe : recipeRepository.findAll()) {
			RecipeOrigin origin = recipe.getOrigin();
			if (origin == null) {
				continue;
			}

			String countryName = label(origin.getCountry());
			String regionName = label(origin.getRegion());

			if (!matches(country, countryName) || !matches(region, regionName)) {
				continue;
			}

			byCountry
					.computeIfAbsent(
							countryName,
							key -> new TreeMap<>(String.CASE_INSENSITIVE_ORDER))
					.computeIfAbsent(regionName, key -> new ArrayList<>())
					.add(recipe);
		}

		return byCountry.entrySet().stream()
				.map(countryEntry -> new RecipeOriginGroupDTO(
						countryEntry.getKey(),
						countryEntry.getValue().entrySet().stream()
								.map(regionEntry -> new RecipeRegionGroupDTO(
										regionEntry.getKey(),
										toSummaries(regionEntry.getValue())))
								.toList()))
				.toList();
	}

	private List<RecipeSummaryDTO> toSummaries(List<Recipe> recipes) {
		return recipes.stream()
				.sorted(Comparator.comparing(
						Recipe::getTitle,
						String.CASE_INSENSITIVE_ORDER))
				.map(recipe -> new RecipeSummaryDTO(
						recipe.getId(),
						recipe.getTitle(),
						recipe.getRecipeImage(),
						recipe.getRating()))
				.toList();
	}

	private boolean matches(String filter, String value) {
		return filter == null
				|| filter.isBlank()
				|| filter.trim().equalsIgnoreCase(value);
	}

	private String label(String value) {
		return value == null || value.isBlank() ? UNSPECIFIED : value.trim();
	}
}
