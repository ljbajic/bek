package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Allergen;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.IngredientCategory;

public record CatalogItemDTO(Long id, String name) {
	public static CatalogItemDTO from(IngredientCategory category) {
		return new CatalogItemDTO(category.getId(), category.getName());
	}

	public static CatalogItemDTO from(Allergen allergen) {
		return new CatalogItemDTO(allergen.getId(), allergen.getName());
	}
}
