package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Config;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Allergen;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Ingredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.IngredientCategory;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeTypeKind;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.UserType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AllergenRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientCategoryRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientRepository;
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
	private final IngredientRepository ingredientRepository;
	private final PasswordEncoder passwordEncoder;

	public DataInitializer(
			AccountRepository accountRepository,
			RecipeTypeRepository recipeTypeRepository,
			IngredientCategoryRepository ingredientCategoryRepository,
			AllergenRepository allergenRepository,
			IngredientRepository ingredientRepository,
			PasswordEncoder passwordEncoder) {
		this.accountRepository = accountRepository;
		this.recipeTypeRepository = recipeTypeRepository;
		this.ingredientCategoryRepository = ingredientCategoryRepository;
		this.allergenRepository = allergenRepository;
		this.ingredientRepository = ingredientRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public void run(String... args) {
		seedAdmin();
		seedRecipeTypes();
		seedIngredientCategories();
		seedAllergens();
		seedIngredients();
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

	private void seedIngredients() {
		if (ingredientRepository.count() > 0) {
			return;
		}

		Map<String, IngredientCategory> categoriesByName = ingredientCategoryRepository.findAll().stream()
				.collect(Collectors.toMap(IngredientCategory::getName, Function.identity()));
		Map<String, Allergen> allergensByName = allergenRepository.findAll().stream()
				.collect(Collectors.toMap(Allergen::getName, Function.identity()));

		ingredientRepository.saveAll(List.of(
				ingredient("јабука", categoriesByName.get("воће")),
				ingredient("банана", categoriesByName.get("воће")),
				ingredient("лимун", categoriesByName.get("воће")),
				ingredient("парадајз", categoriesByName.get("поврће")),
				ingredient("краставац", categoriesByName.get("поврће")),
				ingredient("кромпир", categoriesByName.get("поврће")),
				ingredient("лук", categoriesByName.get("поврће")),
				ingredient("бели лук", categoriesByName.get("поврће")),
				ingredient("шаргарепа", categoriesByName.get("поврће")),
				ingredient("паприка", categoriesByName.get("поврће")),
				ingredient("спанаћ", categoriesByName.get("поврће")),
				ingredient("пилеће месо", categoriesByName.get("месо")),
				ingredient("говеђе месо", categoriesByName.get("месо")),
				ingredient("свињско месо", categoriesByName.get("месо")),
				ingredient("лосос", categoriesByName.get("риба"), allergensByName.get("риба")),
				ingredient("туна", categoriesByName.get("риба"), allergensByName.get("риба")),
				ingredient("млеко", categoriesByName.get("млечни производи"), allergensByName.get("млеко")),
				ingredient("сир", categoriesByName.get("млечни производи"), allergensByName.get("млеко")),
				ingredient("павлака", categoriesByName.get("млечни производи"), allergensByName.get("млеко")),
				ingredient("путер", categoriesByName.get("млечни производи"), allergensByName.get("млеко")),
				ingredient("јаје", null, allergensByName.get("јаја")),
				ingredient("брашно", categoriesByName.get("житарице"), allergensByName.get("глутен")),
				ingredient("пиринач", categoriesByName.get("житарице")),
				ingredient("тестенина", categoriesByName.get("житарице"), allergensByName.get("глутен")),
				ingredient("хлеб", categoriesByName.get("житарице"), allergensByName.get("глутен")),
				ingredient("со", categoriesByName.get("зачини")),
				ingredient("бибер", categoriesByName.get("зачини")),
				ingredient("маслиново уље", categoriesByName.get("зачини")),
				ingredient("шећер", categoriesByName.get("зачини")),
				ingredient("сенф", categoriesByName.get("зачини"), allergensByName.get("слачица")),
				ingredient("сусам", categoriesByName.get("зачини"), allergensByName.get("сусам")),
				ingredient("бадем", categoriesByName.get("орашасти плодови"), allergensByName.get("орашасти плодови")),
				ingredient("орах", categoriesByName.get("орашасти плодови"), allergensByName.get("орашасти плодови")),
				ingredient("кикирики", categoriesByName.get("орашасти плодови"), allergensByName.get("кикирики")),
				ingredient("соја", null, allergensByName.get("соја"))));
	}

	private Ingredient ingredient(String name, IngredientCategory category, Allergen... allergens) {
		Ingredient ingredient = new Ingredient();
		ingredient.setName(name);
		ingredient.setCategory(category);
		ingredient.setAllergens(Arrays.stream(allergens)
				.filter(Objects::nonNull)
				.collect(Collectors.toSet()));
		return ingredient;
	}
}
