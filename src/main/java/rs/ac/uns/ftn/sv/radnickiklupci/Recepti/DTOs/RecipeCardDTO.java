package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.FavoriteRecipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;

public class RecipeCardDTO {
	private Long id;
	private String name;
	private Double averageRating;
	private String imageUrl;
	
	public RecipeCardDTO() {}
	
	public RecipeCardDTO(Recipe recipe) {
		this.id = recipe.getId();
		this.name = recipe.getTitle();
		this.averageRating = recipe.getRating();
		this.imageUrl = recipe.getRecipeImage();
	}
	
	public RecipeCardDTO(FavoriteRecipe recipe) {
		this(recipe.getRecipe());
	}
}
