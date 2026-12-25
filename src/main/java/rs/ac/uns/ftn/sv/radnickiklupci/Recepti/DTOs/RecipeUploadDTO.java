package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import java.util.Collection;
import java.util.List;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeStep;

public record RecipeUploadDTO(
		Integer id,
		String title,
		String imageUrl,
		String country,
		String region,
		String city,
		Double latitude,
		Double longitude,
		Integer dinerCount,
		Collection<Long> types,
		Collection<RecipeIngredientDTO> ingredients,
		List<RecipeStep> steps,
		List<Integer> stepImageIndexes
		) {

}
