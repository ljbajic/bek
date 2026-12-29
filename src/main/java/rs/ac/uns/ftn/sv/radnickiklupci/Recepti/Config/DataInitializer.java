package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Config;

import java.util.Arrays;
import java.util.Date;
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
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.PreparationType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeIngredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeOrigin;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeStep;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeTypeKind;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.UserType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AllergenRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientCategoryRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.RecipeRepository;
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
	private final RecipeRepository recipeRepository;
	private final PasswordEncoder passwordEncoder;

	public DataInitializer(
			AccountRepository accountRepository,
			RecipeTypeRepository recipeTypeRepository,
			IngredientCategoryRepository ingredientCategoryRepository,
			AllergenRepository allergenRepository,
			IngredientRepository ingredientRepository,
			RecipeRepository recipeRepository,
			PasswordEncoder passwordEncoder) {
		this.accountRepository = accountRepository;
		this.recipeTypeRepository = recipeTypeRepository;
		this.ingredientCategoryRepository = ingredientCategoryRepository;
		this.allergenRepository = allergenRepository;
		this.ingredientRepository = ingredientRepository;
		this.recipeRepository = recipeRepository;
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
		seedRecipes();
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

	private void seedRecipes() {
		if (recipeRepository.count() > 0) {
			return;
		}

		Account author = accountRepository.findByEmailIgnoreCase(ADMIN_EMAIL)
				.or(() -> accountRepository.findAll().stream().findFirst())
				.orElse(null);
		if (author == null) {
			log.warn("Cannot seed recipes because no account exists.");
			return;
		}

		Map<String, RecipeType> typesByName = recipeTypeRepository.findAll().stream()
				.collect(Collectors.toMap(RecipeType::getName, Function.identity()));
		Map<String, Ingredient> ingredientsByName = ingredientRepository.findAll().stream()
				.collect(Collectors.toMap(Ingredient::getName, Function.identity()));

		Recipe chickenSoup = new Recipe();
		chickenSoup.setTitle("Пилећа супа са тестенином");
		chickenSoup.setDescription(
				"Топла и утешна домаћа супа од пилећег меса, коренастог поврћа и тестенине. "
				+ "Идеална као предјело или лаган ручак, а најбоље се служи уз свеж хлеб.");
		chickenSoup.setAuthor(author);
		chickenSoup.setRating(4.6);
		chickenSoup.setDinerCount(4);
		chickenSoup.setCreationDate(new Date());
		chickenSoup.setOrigin(origin("Србија", "Војводина", "Нови Сад"));
		setTypes(chickenSoup, typesByName, "ручак", "супа", "мрсна");
		addIngredient(chickenSoup, ingredientsByName, "пилеће месо", 500.0, "г");
		addIngredient(chickenSoup, ingredientsByName, "шаргарепа", 2.0, "ком");
		addIngredient(chickenSoup, ingredientsByName, "лук", 1.0, "ком");
		addIngredient(chickenSoup, ingredientsByName, "тестенина", 100.0, "г");
		addIngredient(chickenSoup, ingredientsByName, "со", 1.0, "кашичица");
		addIngredient(chickenSoup, ingredientsByName, "бибер", 0.5, "кашичица");
		chickenSoup.setSteps(List.of(
				step("Припрема састојака", "Оперите и исецкајте поврће и месо.", PreparationType.RAW, 10),
				step("Кување супе", "Ставите месо и поврће у воду и кувајте на средњој ватри.", PreparationType.COOKING, 40),
				step("Додавање тестенине", "Додајте тестенину и кувајте док не омекша.", PreparationType.COOKING, 10)));

		Recipe pancakes = new Recipe();
		pancakes.setTitle("Палачинке");
		pancakes.setDescription(
				"Танке и мекане палачинке од основних састојака, које се брзо спремају за доручак или десерт. "
				+ "Могу се служити са џемом, кремом, медом или свежим воћем.");
		pancakes.setAuthor(author);
		pancakes.setRating(4.8);
		pancakes.setDinerCount(3);
		pancakes.setCreationDate(new Date());
		pancakes.setOrigin(origin("Србија", "Шумадија", "Крагујевац"));
		setTypes(pancakes, typesByName, "доручак", "десерти", "палачинке", "вегетаријанска");
		addIngredient(pancakes, ingredientsByName, "брашно", 250.0, "г");
		addIngredient(pancakes, ingredientsByName, "млеко", 500.0, "мл");
		addIngredient(pancakes, ingredientsByName, "јаје", 2.0, "ком");
		addIngredient(pancakes, ingredientsByName, "шећер", 2.0, "кашика");
		addIngredient(pancakes, ingredientsByName, "со", 1.0, "прстохват");
		addIngredient(pancakes, ingredientsByName, "путер", 30.0, "г");
		pancakes.setSteps(List.of(
				step("Мешање теста", "Помешајте брашно, млеко, јаја, шећер и со док тесто не постане глатко.", PreparationType.RAW, 10),
				step("Печење палачинки", "Пеците палачинке на загрејаном тигању са мало путера.", PreparationType.BAKING, 20)));

		Recipe pasta = new Recipe();
		pasta.setTitle("Паста са пилећим месом и паприком");
		pasta.setDescription(
				"Заситна и ароматична паста са сочним пилећим месом, паприком и луком на маслиновом уљу. "
				+ "Једноставно јело за сваки дан које се спрема за пола сата.");
		pasta.setAuthor(author);
		pasta.setRating(4.4);
		pasta.setDinerCount(4);
		pasta.setCreationDate(new Date());
		pasta.setOrigin(origin("Србија", "Војводина", "Нови Сад"));
		setTypes(pasta, typesByName, "вечера", "главна јела", "тестенина", "мрсна");
		addIngredient(pasta, ingredientsByName, "тестенина", 300.0, "г");
		addIngredient(pasta, ingredientsByName, "пилеће месо", 400.0, "г");
		addIngredient(pasta, ingredientsByName, "паприка", 1.0, "ком");
		addIngredient(pasta, ingredientsByName, "лук", 1.0, "ком");
		addIngredient(pasta, ingredientsByName, "маслиново уље", 2.0, "кашика");
		addIngredient(pasta, ingredientsByName, "со", 1.0, "кашичица");
		addIngredient(pasta, ingredientsByName, "бибер", 0.5, "кашичица");
		pasta.setSteps(List.of(
				step("Припрема", "Исецкајте месо, лук и паприку.", PreparationType.RAW, 10),
				step("Пржење меса и поврћа", "Пржите месо и поврће на маслиновом уљу.", PreparationType.FRYING, 15),
				step("Динстање пасте", "Додајте скувану тестенину и кратко динстајте.", PreparationType.SIMMERING, 5)));

		Recipe salad = new Recipe();
		salad.setTitle("Салата од парадајза и краставца");
		salad.setDescription(
				"Освежавајућа летња салата од свежег парадајза, краставца и лука, зачињена маслиновим уљем и сољу. "
				+ "Лагано веганско предјело које се одлично слаже са печењем и роштиљем.");
		salad.setAuthor(author);
		salad.setRating(4.2);
		salad.setDinerCount(4);
		salad.setCreationDate(new Date());
		salad.setOrigin(origin("Србија", "Јужна и Источна Србија", "Ниш"));
		setTypes(salad, typesByName, "предјела", "салате", "веганска");
		addIngredient(salad, ingredientsByName, "парадајз", 3.0, "ком");
		addIngredient(salad, ingredientsByName, "краставац", 2.0, "ком");
		addIngredient(salad, ingredientsByName, "лук", 1.0, "ком");
		addIngredient(salad, ingredientsByName, "маслиново уље", 2.0, "кашика");
		addIngredient(salad, ingredientsByName, "со", 1.0, "кашичица");
		salad.setSteps(List.of(
				step("Припрема поврћа", "Оперите и исецкајте парадајз, краставац и лук.", PreparationType.RAW, 10),
				step("Завршна припрема", "Зачините салату маслиновим уљем и сољу.", PreparationType.RAW, 5)));

		recipeRepository.saveAll(List.of(chickenSoup, pancakes, pasta, salad));
		log.info("Seeded {} recipes.", 4);
	}

	private RecipeOrigin origin(String country, String region, String city) {
		RecipeOrigin origin = new RecipeOrigin(country, region);
		origin.setCity(city);
		return origin;
	}

	private void setTypes(Recipe recipe, Map<String, RecipeType> typesByName, String... typeNames) {
		recipe.setTypes(Arrays.stream(typeNames)
				.map(typesByName::get)
				.filter(Objects::nonNull)
				.collect(Collectors.toSet()));
	}

	private void addIngredient(
			Recipe recipe,
			Map<String, Ingredient> ingredientsByName,
			String ingredientName,
			Double amount,
			String unit) {
		Ingredient ing = ingredientsByName.get(ingredientName);
		if (ing != null) {
			recipe.getIngredients().add(new RecipeIngredient(recipe, ing, amount, unit));
		}
	}

	private RecipeStep step(String title, String content, PreparationType type, Integer duration) {
		RecipeStep step = new RecipeStep();
		step.setTitle(title);
		step.setContent(content);
		step.setType(type);
		step.setDuration(duration);
		return step;
	}
}
