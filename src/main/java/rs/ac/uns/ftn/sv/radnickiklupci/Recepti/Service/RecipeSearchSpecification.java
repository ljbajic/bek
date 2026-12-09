package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import org.springframework.data.jpa.domain.Specification;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeSearchRequest;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Allergen;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Ingredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeIngredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeTypeKind;

public final class RecipeSearchSpecification {
    private RecipeSearchSpecification() {}

    public static Specification<Recipe> from(
            RecipeSearchRequest filters,
            Set<Long> availableIngredientIds) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filters.title() != null && !filters.title().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("title")),
                        "%" + filters.title().trim().toLowerCase() + "%"));
            }

            addTypeFilter(predicates, root, query, cb,
                    filters.dishTypeIds(), RecipeTypeKind.DISH);
            addTypeFilter(predicates, root, query, cb,
                    filters.dietTypeIds(), RecipeTypeKind.DIET);
            addTypeFilter(predicates, root, query, cb,
                    filters.mealTypeIds(), RecipeTypeKind.MEAL);

            if (filters.minPreparationTime() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("preparationTimeMinutes"),
                        filters.minPreparationTime().toMinutes()));
            }

            if (filters.maxPreparationTime() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("preparationTimeMinutes"),
                        filters.maxPreparationTime().toMinutes()));
            }

            if (filters.excludedAllergenIds() != null
                    && !filters.excludedAllergenIds().isEmpty()) {
                Subquery<Long> allergenSubquery = query.subquery(Long.class);
                Root<RecipeIngredient> recipeIngredient =
                        allergenSubquery.from(RecipeIngredient.class);
                Join<RecipeIngredient, Ingredient> ingredient =
                        recipeIngredient.join("ingredient");
                Join<Ingredient, Allergen> allergen =
                        ingredient.join("allergens");

                allergenSubquery.select(cb.literal(1L));
                allergenSubquery.where(
                        cb.equal(recipeIngredient.get("recipe"), root),
                        allergen.get("id").in(filters.excludedAllergenIds()));

                predicates.add(cb.not(cb.exists(allergenSubquery)));
            }

            if (filters.maxMissingIngredients() != null) {
                Subquery<Long> missingSubquery = query.subquery(Long.class);
                Root<RecipeIngredient> recipeIngredient =
                        missingSubquery.from(RecipeIngredient.class);

                List<Predicate> missingPredicates = new ArrayList<>();
                missingPredicates.add(
                        cb.equal(recipeIngredient.get("recipe"), root));

                if (availableIngredientIds != null
                        && !availableIngredientIds.isEmpty()) {
                    missingPredicates.add(cb.not(
                            recipeIngredient.get("ingredient")
                                    .get("id")
                                    .in(availableIngredientIds)));
                }

                missingSubquery.select(cb.countDistinct(
                        recipeIngredient.get("ingredient").get("id")));
                missingSubquery.where(missingPredicates.toArray(Predicate[]::new));

                predicates.add(cb.lessThanOrEqualTo(
                        missingSubquery,
                        filters.maxMissingIngredients().longValue()));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static void addTypeFilter(
            List<Predicate> predicates,
            Root<Recipe> root,
            CriteriaQuery<?> query,
            CriteriaBuilder cb,
            Set<Long> typeIds,
            RecipeTypeKind kind) {

        if (typeIds == null || typeIds.isEmpty()) {
            return;
        }

        Subquery<Long> typeSubquery = query.subquery(Long.class);
        Root<Recipe> correlatedRecipe = typeSubquery.correlate(root);
        Join<Recipe, RecipeType> type = correlatedRecipe.join("types");

        typeSubquery.select(cb.literal(1L));
        typeSubquery.where(
                cb.equal(type.get("kind"), kind),
                type.get("id").in(typeIds));

        predicates.add(cb.exists(typeSubquery));
    }
}