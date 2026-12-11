package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import java.util.List;

public record RecipeRegionGroupDTO(
		String region,
		List<RecipeSummaryDTO> recipes) {}
