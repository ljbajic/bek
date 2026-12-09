package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.util.Collection;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PublicUserResponseDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.FavoriteRecipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.FavoriteRecipeRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.RecipeRepository;

@Service
public class UserService {
	@Autowired AccountRepository accountRepository;
	@Autowired RecipeRepository recipeRepository;
	@Autowired FavoriteRecipeRepository favoriteRecipeRepository;
	
	public PublicUserResponseDTO getAccount(String username, boolean showPrivateInfo) {
		Optional<Account> acc = accountRepository.findByUsername(username);
		if (acc.isEmpty()) {
			return null;
		} else {
			Account account = acc.get();
			Collection<Recipe> popular = recipeRepository.findTop5ByAuthorOrderByRatingDesc(account);
			Collection<Recipe> recent = recipeRepository.findTop5ByAuthorOrderByCreationDateDesc(account);
			Long recipeCount = recipeRepository.countByAuthor(account);
			if (showPrivateInfo) {
				Collection<FavoriteRecipe> favorites = favoriteRecipeRepository.findTop5ByUserOrderByAddedOnDesc(account);
				PublicUserResponseDTO dto = new PublicUserResponseDTO(account, recipeCount, popular, recent, favorites);
				return dto;
			} else {
				PublicUserResponseDTO dto = new PublicUserResponseDTO(account, recipeCount, popular, recent);
				return dto;
			}
		}
	}
}
