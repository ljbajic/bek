package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs;

import java.util.Set;

public record RecipeSearchRequest(
        String title,
        Set<Long> dishTypeIds,
        Set<Long> dietTypeIds,
        Set<Long> mealTypeIds,
        TimeValue minPreparationTime,
        TimeValue maxPreparationTime,
        Set<Long> excludedAllergenIds,
        IngredientSource ingredientSource,
        Set<Long> manualIngredientIds,
        Integer maxMissingIngredients) {

    public enum IngredientSource {
        NONE,
        MANUAL,
        PANTRY
    }

    public enum TimeUnit {
        MINUTES,
        HOURS
    }

    public record TimeValue(Integer value, TimeUnit unit) {
        public Integer toMinutes() {
            if (value == null) {
                return null;
            }
            if (unit == null || value < 0) {
                throw new IllegalArgumentException("Invalid preparation time");
            }
            return unit == TimeUnit.HOURS ? Math.multiplyExact(value, 60) : value;
        }
    }
}
