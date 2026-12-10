package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

public record RecipeSummaryDTO(
		Long id,
		String name,
		String imageUrl,
		Double averageRating) {}
