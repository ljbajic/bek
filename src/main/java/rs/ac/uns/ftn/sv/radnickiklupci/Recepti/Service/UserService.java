package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jakarta.annotation.PostConstruct;
import rs.ac.uns.ftn.sv.radnickiklupci.Exceptions.BadFormException;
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
	
	@Autowired FileStorageService fileStorageService;
	
	// Temporary for testing
	@PostConstruct
	public void setupLjbajic() {
		Optional<Account> acc = accountRepository.findByUsername("ljbajic");
		if (!acc.isEmpty()) {
			Account account = acc.get();
			account.setBiography("Collection<Recipe> popular = recipeRepository.findTop5ByAccountOrderByRatingDesc(account);Collection<Recipe> popular = recipeRepository.findTop5ByAccountOrderByRatingDesc(account);Collection<Recipe> popular = recipeRepository.findTop5ByAccountOrderByRatingDesc(account);Collection<Recipe> popular = recipeRepository.findTop5ByAccountOrderByRatingDesc(account);Collection<Recipe> popular = recipeRepository.findTop5ByAccountOrderByRatingDesc(account);Collection<Recipe> popular = recipeRepository.findTop5ByAccountOrderByRatingDesc(account);");
			account.setRegion("Vojvodina");
			accountRepository.save(account);
			accountRepository.flush();
		}
	}
	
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
	
	public Account editAccount(Account account) throws BadFormException {
		String region = account.getRegion();
		String bio = account.getBiography();
		
		Map<String, String> errors = new LinkedHashMap<String, String>();
		
		if (region.length() > 64) {
			errors.put("region", "maxlength");
		}
		if (bio.length() > 1024) {
			errors.put("biography", "maxlength");
		}
		if (!errors.isEmpty()) {
			throw new BadFormException("Account edit failed", errors);
		}
		
		Optional<Account> optionalAcc = accountRepository.findByUsername(account.getUsername());
		if (optionalAcc.isEmpty()) return null;
		Account actual = optionalAcc.get();
		actual.setRegion(account.getRegion());
		actual.setBiography(account.getBiography());
		return accountRepository.save(actual);
	}
	
	public Resource getProfilePicture(String username) throws MalformedURLException {
		try {
			if (username.contains(".")) {
				throw new FileNotFoundException();
			}
			String extension = accountRepository.findByUsername(username).get().getProfilePictureExtension();
			return fileStorageService.load("profilepics", username + "." + extension);
		} catch (FileNotFoundException e) {
			try {
				return fileStorageService.load("defaults", "profilepic.jpg");				
			} catch (FileNotFoundException e2) {
				// ne može baš da se desi al aj kad sam već tu
				return null;
			}
		}
	}
	
	public boolean setProfilePicture(String username, MultipartFile file) {
		String extension = fileStorageService.extensionFromFilename(file.getOriginalFilename());
		Account acc = accountRepository.findByUsername(username).get();
		acc.setProfilePictureExtension(extension);
		accountRepository.save(acc);
		return fileStorageService.store("profilepics", username + "." + extension, file);
	}
	
	@Transactional
	public boolean removeProfilePicture(String username) {
		Account account = accountRepository.findByUsername(username)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"User was not found."));

		return clearProfilePicture(account);
	}

	@Transactional
	public void removeProfilePictureByAccountId(Long accountId) {
		Account account = accountRepository.findById(accountId)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"User was not found."));

		clearProfilePicture(account);
	}

	private boolean clearProfilePicture(Account account) {
		String extension = account.getProfilePictureExtension();

		if (extension != null && !extension.isBlank()) {
			boolean deleted = fileStorageService.delete(
					"profilepics",
					account.getUsername() + "." + extension);

			if (!deleted) {
				throw new ResponseStatusException(
						HttpStatus.INTERNAL_SERVER_ERROR,
						"Profile picture could not be removed.");
			}
		}

		account.setProfilePictureExtension(null);
		accountRepository.save(account);
		return true;
	}
}