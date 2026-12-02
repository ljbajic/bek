package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Config;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Allergen;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.IngredientCategory;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeTypeKind;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.UserType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AllergenRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientCategoryRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.RecipeTypeRepository;

@Component
public class DataInitializer implements CommandLineRunner {
	private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

	private static final String ADMIN_EMAIL = "admin@recepti.rs";
	private static final String ADMIN_USERNAME = "admin";
	private static final String ADMIN_PASSWORD = "admin123";

	private final AccountRepository accountRepository;
	private final RecipeTypeRepository recipeTypeRepository;
	private final IngredientCategoryRepository ingredientCategoryRepository;
	private final AllergenRepository allergenRepository;
	private final PasswordEncoder passwordEncoder;

	public DataInitializer(
			AccountRepository accountRepository,
			RecipeTypeRepository recipeTypeRepository,
			IngredientCategoryRepository ingredientCategoryRepository,
			AllergenRepository allergenRepository,
			PasswordEncoder passwordEncoder) {
		this.accountRepository = accountRepository;
		this.recipeTypeRepository = recipeTypeRepository;
		this.ingredientCategoryRepository = ingredientCategoryRepository;
		this.allergenRepository = allergenRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public void run(String... args) {
		seedAdmin();
		seedRecipeTypes();
		seedIngredientCategories();
		seedAllergens();
	}

	private void seedAdmin() {
		if (accountRepository.existsByUserType(UserType.ADMIN)) {
			return;
		}

		Optional<Account> existing = accountRepository.findByEmailIgnoreCase(ADMIN_EMAIL);
		if (existing.isPresent()) {
			Account account = existing.get();
			account.setUserType(UserType.ADMIN);
			accountRepository.save(account);
			log.info("Promoted existing account {} to administrator.", ADMIN_EMAIL);
			return;
		}

		if (accountRepository.existsByUsernameIgnoreCase(ADMIN_USERNAME)) {
			log.warn("Cannot seed the administrator account: username '{}' is already taken.", ADMIN_USERNAME);
			return;
		}

		Account admin = new Account();
		admin.setEmail(ADMIN_EMAIL);
		admin.setUsername(ADMIN_USERNAME);
		admin.setPassword(passwordEncoder.encode(ADMIN_PASSWORD));
		admin.setUserType(UserType.ADMIN);
		accountRepository.save(admin);
		log.info("Seeded administrator account {}.", ADMIN_EMAIL);
	}

	private void seedRecipeTypes() {
		seedRecipeTypes(RecipeTypeKind.MEAL, List.of(
				"доручак", "ручак", "вечера", "главна јела", "предјела", "салате", "десерти", "пића"));
		seedRecipeTypes(RecipeTypeKind.DISH, List.of(
				"супа", "чорба", "тестенина", "пица", "сендвич", "бургер", "рижото", "јело од меса",
				"јело од рибе", "јело од поврћа", "пекарски производ", "колач", "торта", "палачинке"));
		seedRecipeTypes(RecipeTypeKind.DIET, List.of(
				"вегетаријанска", "веганска", "посна", "мрсна", "хроно", "пескетаријанска"));
	}

	private void seedRecipeTypes(RecipeTypeKind kind, List<String> names) {
		if (recipeTypeRepository.countByKind(kind) > 0) {
			return;
		}
		recipeTypeRepository.saveAll(names.stream().map(name -> new RecipeType(kind, name)).toList());
	}

	private void seedIngredientCategories() {
		if (ingredientCategoryRepository.count() > 0) {
			return;
		}
		ingredientCategoryRepository.saveAll(List.of(
				"поврће", "воће", "месо", "риба", "млечни производи", "житарице", "зачини", "орашасти плодови")
				.stream().map(IngredientCategory::new).toList());
	}

	private void seedAllergens() {
		if (allergenRepository.count() > 0) {
			return;
		}
		allergenRepository.saveAll(List.of(
				"глутен", "млеко", "јаја", "кикирики", "орашасти плодови", "соја", "риба", "ракови",
				"мекуши", "целере", "слачица", "сусам", "лупин", "сулфити")
				.stream().map(Allergen::new).toList());
	}
}
