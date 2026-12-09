package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CatalogItemDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeTypeDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Ingredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeTypeKind;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.AllergenService;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.RecipeTypeService;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Util.PageableFactory;

@RestController
@RequestMapping("/api")
public class PublicRecipeCatalogController {
    private final RecipeTypeService recipeTypeService;
    private final AllergenService allergenService;
    private final IngredientRepository ingredientRepository;

    public PublicRecipeCatalogController(
            RecipeTypeService recipeTypeService,
            AllergenService allergenService,
            IngredientRepository ingredientRepository) {
        this.recipeTypeService = recipeTypeService;
        this.allergenService = allergenService;
        this.ingredientRepository = ingredientRepository;
    }

    @GetMapping("/recipe-types")
    public PageResponse<RecipeTypeDTO> recipeTypes(
            @RequestParam RecipeTypeKind kind,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        return recipeTypeService.list(
                kind, search, page, size, sort, direction);
    }

    @GetMapping("/allergens")
    public PageResponse<CatalogItemDTO> allergens(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        return allergenService.list(
                search, page, size, sort, direction);
    }

    @GetMapping("/ingredients")
    public PageResponse<CatalogItemDTO> ingredients(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = PageableFactory.of(
                page, size, sort, direction);
        String term = search.trim();

        Page<Ingredient> result = term.isEmpty()
                ? ingredientRepository.findAll(pageable)
                : ingredientRepository.findByNameContainingIgnoreCase(
                        term, pageable);

        return PageResponse.from(result.map(ingredient ->
                new CatalogItemDTO(
                        ingredient.getId(),
                        ingredient.getName())));
    }
}