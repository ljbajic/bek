package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import java.util.Collection;
import java.util.Date;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeOrigin;

public record RecipeDTO(
		String title,
		RecipeShortDTO derivedFrom,
		UserShortDTO author,
		Double rating,
		Integer dinerCount,
		Date creationDate,
		Boolean hasDerivations,
		Collection<RecipeTypeDTO> types,
		Integer totalDuration,
		RecipeOrigin origin,
		Collection<RecipeIngredientDTO> ingredients,
		Collection<RecipeStepDTO> steps
		) {
	public RecipeDTO(Recipe r) {
		this(
			r.getTitle(),
			r.getOriginal() != null ? new RecipeShortDTO(r.getOriginal()) : null,
			new UserShortDTO(r.getAuthor()),
			r.getRating(),
			r.getDinerCount(),
			r.getCreationDate(),
			r.getDerived().size() != 0,
			r.getTypes().stream().map(RecipeTypeDTO::from).toList(),
			r.getPreparationTimeMinutes(),
			r.getOrigin(),
			r.getIngredients().stream().map(RecipeIngredientDTO::new).toList(),
			r.getSteps().stream().map(RecipeStepDTO::new).toList()
		);
	}
}
