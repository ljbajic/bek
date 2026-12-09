package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;

public interface RecipeRepository extends JpaRepository<Recipe, Long>{
	List<Recipe> findTop5ByAuthorOrderByRatingDesc(Account account);
	List<Recipe> findTop5ByAuthorOrderByCreationDateDesc(Account account);
	Long countByAuthor(Account account);
}
