package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.FavoriteRecipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;

public interface FavoriteRecipeRepository extends JpaRepository<FavoriteRecipe, Long> {
	Optional<FavoriteRecipe> findByUserAndRecipe(Account account, Recipe recipe);
	List<FavoriteRecipe> findTop5ByUserOrderByAddedOnDesc(Account account);
	void deleteByRecipe(Recipe r);
	
	@Query("SELECT fr FROM FavoriteRecipe fr WHERE fr.user.username = :username AND fr.recipe.id = :recipeId")
	Optional<FavoriteRecipe> findByUsernameAndRecipeId(@Param("username") String username, @Param("recipeId") Long recipeId);
}
