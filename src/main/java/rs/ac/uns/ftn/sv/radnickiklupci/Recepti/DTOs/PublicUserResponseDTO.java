package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.FavoriteRecipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;

import java.util.Collection;

public class PublicUserResponseDTO {
	private Long id;
	private String username;
	private String image;
	private String region = "";
	private String biography = "";
	private Long recipeCount = 0L;
	private Collection<RecipeCardDTO> popular;
	private Collection<RecipeCardDTO> recent;
	private Collection<RecipeCardDTO> favorite;
	
	public PublicUserResponseDTO() {}
	
	public PublicUserResponseDTO(Account account, Long recipeCount, Collection<Recipe> popular, Collection<Recipe> recent) {
		this.id = account.getId();
		this.username = account.getUsername();
		this.image = account.getImageLocation();
		this.region = account.getRegion();
		this.biography = account.getBiography();
		this.recipeCount = recipeCount;
		
		this.popular = popular.stream().map(RecipeCardDTO::new).toList();
		this.recent = recent.stream().map(RecipeCardDTO::new).toList();
	}
	
	public PublicUserResponseDTO(Account account, Long recipeCount, Collection<Recipe> popular, Collection<Recipe> recent, Collection<FavoriteRecipe> favorite) {
		this(account, recipeCount, popular, recent);
		this.favorite = favorite.stream().map(RecipeCardDTO::new).toList();
	}
	
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getRegion() {
		return region;
	}
	public void setRegion(String region) {
		this.region = region;
	}
	public String getBiography() {
		return biography;
	}
	public void setBiography(String biography) {
		this.biography = biography;
	}

	public Collection<RecipeCardDTO> getPopular() {
		return popular;
	}

	public void setPopular(Collection<RecipeCardDTO> popular) {
		this.popular = popular;
	}

	public Collection<RecipeCardDTO> getRecent() {
		return recent;
	}

	public void setRecent(Collection<RecipeCardDTO> recent) {
		this.recent = recent;
	}

	public Collection<RecipeCardDTO> getFavorite() {
		return favorite;
	}

	public void setFavorite(Collection<RecipeCardDTO> favorite) {
		this.favorite = favorite;
	}

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

	public Long getRecipeCount() {
		return recipeCount;
	}

	public void setRecipeCount(Long recipeCount) {
		this.recipeCount = recipeCount;
	}	
}
