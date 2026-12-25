package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;

public record RecipeShortDTO(
		Long id,
		String title,
		String author) {
	public RecipeShortDTO(Recipe r) {
		this(r.getId(), r.getTitle(), r.getAuthor().getUsername());
	}
}
