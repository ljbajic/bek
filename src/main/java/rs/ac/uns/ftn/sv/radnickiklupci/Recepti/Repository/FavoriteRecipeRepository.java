package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.FavoriteRecipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;

public interface FavoriteRecipeRepository extends JpaRepository<FavoriteRecipe, Long> {
	Optional<FavoriteRecipe> findByUserAndRecipe(Account account, Recipe recipe);
	List<FavoriteRecipe> findTop5ByUserOrderByAddedOnDesc(Account account);
	void deleteByRecipe(Recipe r);
}
