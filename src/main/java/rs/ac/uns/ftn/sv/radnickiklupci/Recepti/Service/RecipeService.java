package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.BeanIsNotAFactoryException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityNotFoundException;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeIngredientShortDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeUploadDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Ingredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeIngredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeOrigin;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.RecipeRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.RecipeTypeRepository;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.FavoriteRecipeRepository;

@Service
public class RecipeService {
	@Autowired
	AccountRepository accountRepository;
	@Autowired
	FileStorageService fileService;
	@Autowired
	RecipeRepository recipeRepository;
	@Autowired
	IngredientRepository ingredientRepository;
	@Autowired
	RecipeTypeRepository recipeTypeRepository;
	@Autowired
	FavoriteRecipeRepository favoriteRecipeRepository;
	
	private Set<RecipeIngredient> convertIngredients(Recipe recipe, Collection<RecipeIngredientShortDTO> dtos) {
		Set<RecipeIngredient> ingredients = new HashSet<RecipeIngredient>();
		
		for (RecipeIngredientShortDTO dto: dtos) {
			Ingredient in = ingredientRepository.getById(dto.ingredientId());
			RecipeIngredient recipeIngredient = new RecipeIngredient(recipe, in, dto.amount(), dto.unit());
			ingredients.add(recipeIngredient);
		}
		
		return ingredients;
	}

	@Transactional
	public void deleteForModeration(Long recipeId) {
		Recipe recipe = recipeRepository.findById(recipeId)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Recipe was not found."));

		favoriteRecipeRepository.deleteByRecipe_Id(recipeId);

		for (Recipe derivedRecipe : recipeRepository.findByOriginal_Id(recipeId)) {
			derivedRecipe.setOriginal(null);
		}

		recipeRepository.delete(recipe);
	}
	
	public Recipe createNewRecipe(RecipeUploadDTO recipeDto, MultipartFile headerImage, List<MultipartFile> stepImages, String authorUsername) {
		if (recipeDto.id() != null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Recipe ID must not be provided when creating a new recipe.");
		}
		
		Recipe recipe = new Recipe();
		Account author = accountRepository.findByUsername(authorUsername)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.UNAUTHORIZED,
						"Authenticated account was not found."));
		
		recipe.setTitle(recipeDto.title());
		recipe.setAuthor(author);
		recipe.setRating(0.);
		recipe.setDinerCount(2); // TODO: Ispravi
		recipe.setCreationDate(new Date());
		
		if (headerImage != null && !headerImage.isEmpty()) {
			String headerUrl = fileService.storeWithRandomName("recipes", headerImage);
			if (headerUrl != null) {
				recipe.setRecipeImage(headerUrl);
			}
		}		
		
		recipe.setIngredients(convertIngredients(recipe, recipeDto.ingredients()));
		RecipeOrigin origin = new RecipeOrigin(recipeDto.country(), recipeDto.region());
		origin.setCity(recipeDto.city());
		origin.setLatitude(recipeDto.latitude());
		origin.setLongitude(recipeDto.longitude());
		recipe.setOrigin(origin);
		
		Set<RecipeType> types = new HashSet<RecipeType>();
		for (Long typeId: recipeDto.types()) {
			Optional<RecipeType> type = recipeTypeRepository.findById(typeId);
			types.add(type.get());
		}
		recipe.setTypes(types);
		
		if (stepImages != null && !stepImages.isEmpty()) {
			List<Integer> stepImageIndexes = recipeDto.stepImageIndexes();
			if (stepImageIndexes == null || stepImageIndexes.size() != stepImages.size()) {
				throw new ResponseStatusException(
						HttpStatus.BAD_REQUEST,
						"Each step image must have a matching step image index.");
			}

			for (int i = 0; i < stepImages.size(); i++) {
				MultipartFile file = stepImages.get(i);
				if (file == null || file.isEmpty()) {
					continue;
				}
				Integer stepIndex = stepImageIndexes.get(i);
				if (stepIndex == null
						|| recipeDto.steps() == null
						|| stepIndex < 0
						|| stepIndex >= recipeDto.steps().size()) {
					throw new ResponseStatusException(
							HttpStatus.BAD_REQUEST,
							"Step image index is out of range.");
				}
				String filename = fileService.storeWithRandomName("recipes", file);
				if (filename != null) {
					recipeDto.steps().get(stepIndex).setImage(filename);
				}
			}
		}
		recipe.setSteps(recipeDto.steps());
		
		return recipeRepository.save(recipe);
	}
	
	public RecipeDTO getRecipeDTO(Long id) {
		Optional<Recipe> r = recipeRepository.findById(id);
		if (r.isEmpty()) {
			return null;
		}
		return new RecipeDTO(r.get());
	}
	
	public Resource getHeaderImage(Long id) throws MalformedURLException {
		try {
			Recipe recipe = recipeRepository.findById(id)
					.orElseThrow(() -> new ResponseStatusException(
							HttpStatus.NOT_FOUND,
							"Recipe with given id not found."));
			if (recipe.getRecipeImage() != null) {
				return fileService.load("recipes", recipe.getRecipeImage());				
			}
		} catch (FileNotFoundException e) {
			// prođi do backup slike
		}
		
		try {
			return fileService.load("defaults", "recipeheader.jpg");				
		} catch (FileNotFoundException e2) {
			// ne može baš da se desi al aj kad sam već tu
			return null;
		}
	}

	public Resource getStepImage(Long id, Integer stepIndex) throws MalformedURLException {
		try {
			Recipe recipe = recipeRepository.findById(id)
					.orElseThrow(() -> new ResponseStatusException(
							HttpStatus.NOT_FOUND,
							"Recipe with given id not found."));
			if (recipe.getRecipeImage() != null) {
				return fileService.load("recipes", recipe.getRecipeImage());				
			}
		} catch (FileNotFoundException e) {
			// prođi do null
		}
		return null;
	}
}
