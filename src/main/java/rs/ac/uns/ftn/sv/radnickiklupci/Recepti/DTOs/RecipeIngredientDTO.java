package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import java.util.Collection;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Allergen;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Ingredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeIngredient;

public record RecipeIngredientDTO(
		String name,
		Collection<String> allergens,
		Double amount,
		String unit) {
	public RecipeIngredientDTO(Ingredient ing, Double amount, String unit) {
		this(ing.getName(),
				ing.getAllergens()
					.stream()
					.map(Allergen::getName).toList(),
				amount,
				unit);
	}
	
	public RecipeIngredientDTO(RecipeIngredient ri) {
		this(ri.getIngredient(), ri.getAmount(), ri.getUnit());
	}
}
