package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeTypeKind;

public record RecipeTypeDTO(Long id, String name, RecipeTypeKind kind) {
	// TODO: Replace ts with a constructor
	public static RecipeTypeDTO from(RecipeType recipeType) {
		return new RecipeTypeDTO(recipeType.getId(), recipeType.getName(), recipeType.getKind());
	}
}
