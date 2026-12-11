package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import java.util.List;

public record RecipeOriginGroupDTO(
		String country,
		List<RecipeRegionGroupDTO> regions) {}
