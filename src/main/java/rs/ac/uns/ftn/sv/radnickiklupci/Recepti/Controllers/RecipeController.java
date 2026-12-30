package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import java.net.MalformedURLException;
import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeCardDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeUploadDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.RecipeService;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {
	@Autowired
	RecipeService recipeService;
	
	@PreAuthorize("isAuthenticated()")
	@PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Long> uploadNewRecipe(
			@RequestPart("recipe") RecipeUploadDTO recipe,
			@RequestPart(value = "image", required = false) MultipartFile header,
			@RequestPart(value = "stepImages", required = false) List<MultipartFile> stepImages,
			Authentication auth) {
		if (auth == null) {
			return new ResponseEntity<Long>(HttpStatus.UNAUTHORIZED);
		}
		
		Recipe res = recipeService.createNewRecipe(recipe, header, stepImages, auth.getName());
		return new ResponseEntity<Long>(res.getId(), HttpStatus.CREATED);
	}
	
	@PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Long> updateRecipe(
			@PathVariable Long id,
			@RequestPart("recipe") RecipeUploadDTO recipe,
			@RequestPart(value = "image", required = false) MultipartFile header,
			@RequestPart(value = "stepImages", required = false) List<MultipartFile> stepImages,
			Authentication auth) {
	if (auth == null) {
		return new ResponseEntity<Long>(HttpStatus.UNAUTHORIZED);
	}
	
	recipeService.updateRecipe(id, recipe, header, stepImages, auth.getName());
	return new ResponseEntity<Long>(id, HttpStatus.OK);
	}
	
	@GetMapping(value="/{id}/headerImage")
	public ResponseEntity<Resource> getHeaderImage(@PathVariable Long id) {
		try {
			Resource resource = recipeService.getHeaderImage(id);
			MediaType type = MediaTypeFactory.getMediaType(resource)
					.orElse(MediaType.APPLICATION_OCTET_STREAM);
	    	return ResponseEntity.ok()
	    			.cacheControl(CacheControl.maxAge(Duration.ofMinutes(10)))
	    			.contentType(type)
	    			.body(resource);
		} catch (MalformedURLException e) {
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@GetMapping(value="/{id}/stepImages/{stepIndex}")
	public ResponseEntity<Resource> getStepImage(@PathVariable Long id, @PathVariable Integer stepIndex) {
		try {
			Resource resource = recipeService.getStepImage(id, stepIndex);
			if (resource == null) {
				return ResponseEntity.notFound().build();
			}
			MediaType type = MediaTypeFactory.getMediaType(resource)
					.orElse(MediaType.APPLICATION_OCTET_STREAM);
	    	return ResponseEntity.ok()
	    			.cacheControl(CacheControl.maxAge(Duration.ofMinutes(10)))
	    			.contentType(type)
	    			.body(resource);
		} catch (MalformedURLException e) {
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@GetMapping(value="/{id}")
	public ResponseEntity<RecipeDTO> getRecipe(@PathVariable Long id, Authentication auth) {
		String user = null;
		if (auth != null) {
			user = auth.getName();
		}
		
		RecipeDTO dto = recipeService.getRecipeDTO(id, user);
		if (dto == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(dto);
	}
	
	@DeleteMapping(value="/{id}")
	public ResponseEntity<Void> deleteRecipe(@PathVariable Long id, Authentication auth) {
		if (auth == null) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}
		recipeService.deleteOwnRecipe(id, auth.getName());
		return ResponseEntity.noContent().build();
	}
	
	@PreAuthorize("isAuthenticated()")
	@PutMapping(value="/{id}/favorite")
	public ResponseEntity<Void> addFavorite(@PathVariable Long id, Authentication auth) {
		recipeService.makeFavorite(id, auth.getName());
		return ResponseEntity.ok(null);
	}
	
	@PreAuthorize("isAuthenticated()")
	@DeleteMapping(value="/{id}/favorite")
	public ResponseEntity<Void> removeFavorite(@PathVariable Long id, Authentication auth) {
		recipeService.removeFavorite(id, auth.getName());
		return ResponseEntity.ok(null);
	}
}
