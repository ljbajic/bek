package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.FavoriteRecipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;

public record RecipeCardDTO(
		Long id,
		String name,
		Double averageRating,
		String imageUrl) {
	
	public RecipeCardDTO(Recipe recipe) {
		this(recipe.getId(),
				recipe.getTitle(),
				recipe.getRating(),
				recipe.getRecipeImage());
	}
	
	public RecipeCardDTO(FavoriteRecipe recipe) {
		this(recipe.getRecipe());
	}
}