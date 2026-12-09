package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

public record RecipeSearchResult(
        Long id,
        String name,
        String imageUrl,
        Double averageRating,
        Long missingIngredients,
        Boolean canPrepareNow) {}