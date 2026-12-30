package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.FavoriteRecipe;

public interface FavoriteRecipeRepository extends JpaRepository<FavoriteRecipe, Long> {
	List<FavoriteRecipe> findTop5ByUserOrderByAddedOnDesc(Account account);
	void deleteByRecipe_Id(Long recipeId);
}
