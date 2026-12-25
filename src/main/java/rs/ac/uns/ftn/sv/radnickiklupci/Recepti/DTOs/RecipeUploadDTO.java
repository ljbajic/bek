package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import java.util.Collection;
import java.util.List;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeStep;

public record RecipeUploadDTO(
		Integer id,
		String title,
//		String imageUrl,
		// TODO: ove bih realno mogao da kombinujem u RecipeOrigin 
		String country,
		String region,
		String city,
		Double latitude,
		Double longitude,
		Integer dinerCount,
		Collection<Long> types,
		Collection<RecipeIngredientShortDTO> ingredients,
		List<RecipeStep> steps,
		List<Integer> stepImageIndexes
		) {

}
