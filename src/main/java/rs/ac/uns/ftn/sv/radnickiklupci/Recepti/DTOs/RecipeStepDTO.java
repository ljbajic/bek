package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.PreparationType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeStep;

public record RecipeStepDTO(
		String id,
		String title,
		String content,
		PreparationType type,
		Boolean hasImage,
		Integer duration) {
	public RecipeStepDTO(RecipeStep step) {
		this(step.getId(),
				step.getTitle(),
				step.getContent(),
				step.getType(),
				step.image != null,
				step.duration);
	}

	public RecipeStep getStep() {
		RecipeStep rs = new RecipeStep();
		rs.setTitle(title);
		rs.setContent(content);
		rs.setType(type);
		rs.setDuration(duration);
		return rs;
	}
}
