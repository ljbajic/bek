package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.CatalogItemDTO;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.DTOs.PageResponse;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Ingredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.PantryItem;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.PantryRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Util.PageableFactory;

@Service
public class PantryService {
    private final AccountRepository accountRepository;
    private final IngredientRepository ingredientRepository;
    private final PantryRepository pantryRepository;

    public PantryService(
            AccountRepository accountRepository,
            IngredientRepository ingredientRepository,
            PantryRepository pantryRepository) {
        this.accountRepository = accountRepository;
        this.ingredientRepository = ingredientRepository;
        this.pantryRepository = pantryRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<CatalogItemDTO> list(
            String username,
            int page,
            int size) {
        Account account = findAccount(username);
        Pageable pageable = PageableFactory.of(page, size, "id", "asc");

        Page<PantryItem> result =
                pantryRepository.findAllByAccount_Id(
                        account.getId(), pageable);

        return PageResponse.from(result.map(item ->
                new CatalogItemDTO(
                        item.getIngredient().getId(),
                        item.getIngredient().getName())));
    }

    @Transactional
    public CatalogItemDTO add(String username, Long ingredientId) {
        Account account = findAccount(username);
        Ingredient ingredient = ingredientRepository.findById(ingredientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ingredient was not found."));

        boolean alreadyInPantry =
                pantryRepository.existsByAccount_IdAndIngredient_Id(
                        account.getId(), ingredientId);

        if (!alreadyInPantry) {
            pantryRepository.save(new PantryItem(account, ingredient));
        }

        return new CatalogItemDTO(
                ingredient.getId(),
                ingredient.getName());
    }

    @Transactional
    public void remove(String username, Long ingredientId) {
        Account account = findAccount(username);
        pantryRepository.deleteByAccount_IdAndIngredient_Id(
                account.getId(), ingredientId);
    }

    private Account findAccount(String username) {
        return accountRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated account was not found."));
    }
}