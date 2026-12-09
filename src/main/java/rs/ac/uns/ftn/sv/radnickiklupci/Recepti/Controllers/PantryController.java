package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CatalogItemDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.PantryService;

@RestController
@RequestMapping("/api/pantry")
public class PantryController {
    private final PantryService pantryService;

    public PantryController(PantryService pantryService) {
        this.pantryService = pantryService;
    }

    @GetMapping
    public PageResponse<CatalogItemDTO> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size,
            Authentication authentication) {
        return pantryService.list(authenticatedUsername(authentication), page, size);
    }

    @PostMapping("/{ingredientId}")
    public ResponseEntity<CatalogItemDTO> add(
            @PathVariable Long ingredientId,
            Authentication authentication) {
        CatalogItemDTO item = pantryService.add(
                authenticatedUsername(authentication), ingredientId);
        return new ResponseEntity<>(item, HttpStatus.CREATED);
    }

    @DeleteMapping("/{ingredientId}")
    public ResponseEntity<Void> remove(
            @PathVariable Long ingredientId,
            Authentication authentication) {
        pantryService.remove(
                authenticatedUsername(authentication), ingredientId);
        return ResponseEntity.noContent().build();
    }

    private String authenticatedUsername(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Login is required to access the pantry.");
        }

        return authentication.getName();
    }
}