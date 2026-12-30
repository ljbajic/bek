package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeSearchRequest;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.RecipeSearchResult;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.RecipeSearchService;

@RestController
@RequestMapping("/api/recipes")
public class RecipeSearchController {
    private static final int MAX_PAGE_SIZE = 100;

    private final RecipeSearchService recipeSearchService;
    private final AccountRepository accountRepository;

    public RecipeSearchController(
            RecipeSearchService recipeSearchService,
            AccountRepository accountRepository) {
        this.recipeSearchService = recipeSearchService;
        this.accountRepository = accountRepository;
    }

    @PostMapping("/search")
    public PageResponse<RecipeSearchResult> search(
            @RequestBody RecipeSearchRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Authentication authentication) {

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE));

        Account account = null;
        if (request.ingredientSource()
                == RecipeSearchRequest.IngredientSource.PANTRY) {
            String username = authenticatedUsername(authentication);
            account = accountRepository.findByUsername(username)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED,
                            "Authenticated account was not found."));
        }

        return recipeSearchService.search(request, account, pageable);
    }

    private String authenticatedUsername(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Login is required to search your pantry.");
        }

        return authentication.getName();
    }

    @GetMapping("/popular")
    public List<RecipeSearchResult> popular() {
        return recipeSearchService.getPopularRecipes();
    }

    @GetMapping("/newest")
    public List<RecipeSearchResult> newest() {
        return recipeSearchService.getNewestRecipes();
    }
}