package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository;

import java.util.List;
import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;

public interface RecipeRepository
        extends JpaRepository<Recipe, Long>, JpaSpecificationExecutor<Recipe> {

    List<Recipe> findTop5ByAuthorOrderByRatingDesc(Account account);
    List<Recipe> findTop5ByAuthorOrderByCreationDateDesc(Account account);
    List<Recipe> findTop5ByOrderByRatingDesc();
    List<Recipe> findTop5ByOrderByCreationDateDesc();
    List<Recipe> findByOriginal_Id(Long originalId);
    Long countByAuthor(Account account);
    
    @Modifying(clearAutomatically = true)
    @Query("UPDATE Recipe r SET r.original = null WHERE r.original = :original")
    void removeOriginalRecipeReference(@Param("original") Recipe original);
    
    interface MissingIngredientCount {
        Long getRecipeId();
        Long getMissingCount();
    }

    @Query("""
        select ri.recipe.id as recipeId,
               count(distinct ri.ingredient.id) as missingCount
        from RecipeIngredient ri
        where ri.recipe.id in :recipeIds
          and ri.ingredient.id not in :availableIngredientIds
        group by ri.recipe.id
        """)
    List<MissingIngredientCount> countMissingIngredients(
            @Param("recipeIds") Collection<Long> recipeIds,
            @Param("availableIngredientIds") Collection<Long> availableIngredientIds);

    @Query("""
        select ri.recipe.id as recipeId,
               count(distinct ri.ingredient.id) as missingCount
        from RecipeIngredient ri
        where ri.recipe.id in :recipeIds
        group by ri.recipe.id
        """)
    List<MissingIngredientCount> countAllIngredients(
            @Param("recipeIds") Collection<Long> recipeIds);
}
