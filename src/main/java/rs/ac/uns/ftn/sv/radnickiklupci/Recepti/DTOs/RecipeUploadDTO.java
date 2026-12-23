package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import java.util.Collection;
import java.util.List;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeStep;

public record RecipeUploadDTO(
		Integer id,
		String title,
		String imageUrl,
		Collection<Long> types,
		Collection<RecipeIngredientDTO> ingredients,
		List<RecipeStep> steps,
		List<Integer> stepImageIndexes
		) {

}
