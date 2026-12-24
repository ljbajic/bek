package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import java.time.Instant;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.CategoryRequestStatus;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.IngredientCategoryRequest;

public record CategoryRequestDTO(
		Long id,
		String name,
		String description,
		Long ingredientId,
		String ingredientName,
		String requestedBy,
		Instant createdAt,
		CategoryRequestStatus status,
		String adminNote,
		Long resolvedCategoryId,
		String resolvedCategoryName,
		Instant resolvedAt,
		String resolvedBy) {

	public static CategoryRequestDTO from(IngredientCategoryRequest request) {
		return new CategoryRequestDTO(
				request.getId(),
				request.getProposedName(),
				request.getDescription(),
				request.getIngredient().getId(),
				request.getIngredient().getName(),
				request.getRequestedBy().getUsername(),
				request.getCreatedAt(),
				request.getStatus(),
				request.getAdminNote(),
				request.getResolvedCategory() == null ? null : request.getResolvedCategory().getId(),
				request.getResolvedCategory() == null ? null : request.getResolvedCategory().getName(),
				request.getResolvedAt(),
				request.getResolvedBy() == null ? null : request.getResolvedBy().getUsername());
	}
}
