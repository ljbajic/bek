package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import java.util.Collection;
import java.util.List;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeStep;

public record RecipeUploadDTO(
		Long id,
		String title,
		Boolean hasImage,
		String description,
		Integer dinerCount,
		// TODO: ove bih realno mogao da kombinujem u RecipeOrigin 
		String country,
		String region,
		String city,
		Double latitude,
		Double longitude,
		Collection<Long> types,
		Collection<RecipeIngredientShortDTO> ingredients,
		List<RecipeStepDTO> steps,
		List<Integer> stepImageIndexes
		) {

}
