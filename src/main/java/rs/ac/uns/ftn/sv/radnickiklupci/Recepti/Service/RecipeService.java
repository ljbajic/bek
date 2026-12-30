package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
import jakarta.transaction.Transactional;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeIngredientShortDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeStepDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeUploadDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.FavoriteRecipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Ingredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeIngredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeOrigin;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeStep;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.RecipeRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.RecipeTypeRepository;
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
  
	private void applyStepImages(List<RecipeStep> steps, List<MultipartFile> stepImages, List<Integer> stepImageIndexes) {
		if (stepImages == null || stepImages.isEmpty()) {
			return;
		}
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
			if (stepIndex == null || stepIndex < 0 || stepIndex >= steps.size()) {
				throw new ResponseStatusException(
						HttpStatus.BAD_REQUEST,
						"Step image index is out of range.");
			}
			String filename = fileService.storeWithRandomName("recipes", file);
			if (filename != null) {
				steps.get(stepIndex).setImage(filename);
			}
		}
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
		recipe.setDescription(recipeDto.description());
		recipe.setAuthor(author);
		recipe.setRating(0.);
		recipe.setDinerCount(recipeDto.dinerCount());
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
			types.add(recipeTypeRepository.findById(typeId).get());
		}
		recipe.setTypes(types);
		
		List<RecipeStep> steps = new ArrayList<RecipeStep>();
		if (recipeDto.steps() != null) {
			for (RecipeStepDTO stepDto : recipeDto.steps()) {
				steps.add(stepDto.getStep());
			}
		}
		applyStepImages(steps, stepImages, recipeDto.stepImageIndexes());
		recipe.setSteps(steps);
		
		return recipeRepository.save(recipe);
	}
	
	@Transactional
	public void updateRecipe(Long id, RecipeUploadDTO recipeDto, MultipartFile headerImage, List<MultipartFile> stepImages, String authorUsername) {
		Recipe recipe = recipeRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		if (!recipe.getAuthor().getUsername().equals(authorUsername)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You're not the author of the recipe.");
		}
		
		recipe.setTitle(recipeDto.title());
		recipe.setDescription(recipeDto.description());
		recipe.setDinerCount(recipeDto.dinerCount());
				
		if (Boolean.FALSE.equals(recipeDto.hasImage())) {
			recipe.setRecipeImage(null);
		} else if (headerImage != null && !headerImage.isEmpty()) {
			String headerUrl = fileService.storeWithRandomName("recipes", headerImage);
			if (headerUrl != null) {
				recipe.setRecipeImage(headerUrl);
			}
		}
		
		recipe.getIngredients().clear();
		recipeRepository.flush();
		recipe.getIngredients().addAll(convertIngredients(recipe, recipeDto.ingredients()));
		RecipeOrigin origin = new RecipeOrigin(recipeDto.country(), recipeDto.region());
		origin.setCity(recipeDto.city());
		origin.setLatitude(recipeDto.latitude());
		origin.setLongitude(recipeDto.longitude());
		recipe.setOrigin(origin);
		
		Set<RecipeType> types = new HashSet<RecipeType>();
		for (Long typeId: recipeDto.types()) {
			types.add(recipeTypeRepository.findById(typeId).get());
		}
		recipe.setTypes(types);

		List<RecipeStep> oldSteps = recipe.getSteps() == null ? List.of() : recipe.getSteps();
		Map<String, RecipeStep> oldStepsById = new HashMap<String, RecipeStep>();
		for (RecipeStep oldStep : oldSteps) {
			if (oldStep.getId() != null) {
				oldStepsById.put(oldStep.getId(), oldStep);
			}
		}
		List<RecipeStep> steps = new ArrayList<RecipeStep>();
		Set<String> seenStepIds = new HashSet<String>();
		if (recipeDto.steps() != null) {
			for (RecipeStepDTO stepDto : recipeDto.steps()) {
				RecipeStep step = stepDto.getStep();
				RecipeStep oldStep = stepDto.id() == null ? null : oldStepsById.get(stepDto.id());
				if (oldStep != null) {
					step.setId(oldStep.getId());
					if (Boolean.TRUE.equals(stepDto.hasImage())) {
						step.setImage(oldStep.getImage());
					}
				}
				if (!seenStepIds.add(step.getId())) {
					throw new ResponseStatusException(
							HttpStatus.BAD_REQUEST,
							"Recipe steps must have unique IDs.");
				}
				steps.add(step);
			}
		}
		applyStepImages(steps, stepImages, recipeDto.stepImageIndexes());
		recipe.setSteps(steps);

		recipeRepository.save(recipe);
	}
	
	@Transactional
	public void deleteRecipe(Recipe r) {
		favoriteRecipeRepository.deleteByRecipe(r);
		recipeRepository.removeOriginalRecipeReference(r);
		recipeRepository.delete(r);
	}
	
	public void deleteOwnRecipe(Long id, String requesterUsername) {
		Optional<Recipe> optR = recipeRepository.findById(id);
		if (optR.isEmpty()) { return; }
		
		Recipe r = optR.get();
		if (!r.getAuthor().getUsername().equals(requesterUsername)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN);
		}
		
		deleteRecipe(r);
	}
	
	public void deleteForModeration(Long id) {
		Optional<Recipe> optR = recipeRepository.findById(id);
		if (optR.isEmpty()) { return; }
		Recipe recipe = optR.get();
		deleteRecipe(recipe);
	}
	
	public RecipeDTO getRecipeDTO(Long id, String requesterUsername) {
		Optional<Recipe> or = recipeRepository.findById(id);
		if (or.isEmpty()) {
			return null;
		}
		Recipe r = or.get();
		Boolean isFavorite = (requesterUsername != null &&
				favoriteRecipeRepository.findByUsernameAndRecipeId(requesterUsername, id).isPresent());
		RecipeDTO dto = new RecipeDTO(r, isFavorite);
		return dto;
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
		Recipe recipe = recipeRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Recipe with given id not found."));
		List<RecipeStep> steps = recipe.getSteps();
		if (steps == null || stepIndex == null || stepIndex < 0 || stepIndex >= steps.size()) {
			return null;
		}
		String image = steps.get(stepIndex).getImage();
		if (image == null) {
			return null;
		}
		try {
			return fileService.load("recipes", image);
		} catch (FileNotFoundException e) {
			return null;
		}
	}

	public void makeFavorite(Long id, String name) {
		Recipe r = recipeRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe with given id not found."));
		Account acc = accountRepository.findByUsername(name).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User with given username not found."));
		if (favoriteRecipeRepository.findByUserAndRecipe(acc, r).isPresent()) {
			return;
		}
		
		FavoriteRecipe fr = new FavoriteRecipe();
		fr.setRecipe(r);
		fr.setUser(acc);
		fr.setAddedOn(new Date());
		favoriteRecipeRepository.save(fr);
	}

	public void removeFavorite(Long id, String name) {
		Recipe r = recipeRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe with given id not found."));
		Account acc = accountRepository.findByUsername(name).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User with given username not found."));
		Optional<FavoriteRecipe> ofr = favoriteRecipeRepository.findByUserAndRecipe(acc, r);
		if (ofr.isEmpty()) {
			return;
		}
		
		favoriteRecipeRepository.delete(ofr.get());
	}
}
