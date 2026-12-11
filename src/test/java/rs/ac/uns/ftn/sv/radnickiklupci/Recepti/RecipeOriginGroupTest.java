package rs.ac.uns.ftn.sv.radnickiklupci.Recepti;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Date;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Recipe;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.RecipeOrigin;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.RecipeRepository;

@SpringBootTest
@AutoConfigureMockMvc
class RecipeOriginGroupTest {
	@Autowired
	MockMvc mockMvc;

	@Autowired
	RecipeRepository recipeRepository;

	@Autowired
	AccountRepository accountRepository;

	@Test
	void groupsRecipesByCountryAndRegion() throws Exception {
		String country = "Groupland " + UUID.randomUUID();
		createRecipe(country, "Beta", "Zeta");
		createRecipe(country, "Alpha", "Aaa");
		createRecipe(country, "Beta", "Aaa");

		mockMvc.perform(get("/api/recipes/by-origin").param("country", country))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].country").value(country))
				.andExpect(jsonPath("$[0].regions.length()").value(2))
				.andExpect(jsonPath("$[0].regions[0].region").value("Alpha"))
				.andExpect(jsonPath("$[0].regions[0].recipes[0].name").value("Aaa"))
				.andExpect(jsonPath("$[0].regions[1].region").value("Beta"))
				.andExpect(jsonPath("$[0].regions[1].recipes.length()").value(2));
	}

	@Test
	void filtersByCountryAndRegion() throws Exception {
		String country = "Filterland " + UUID.randomUUID();
		createRecipe(country, "North", "Northern dish");
		createRecipe(country, "South", "Southern dish");

		mockMvc.perform(get("/api/recipes/by-origin")
				.param("country", country)
				.param("region", "south"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].regions.length()").value(1))
				.andExpect(jsonPath("$[0].regions[0].region").value("South"))
				.andExpect(jsonPath("$[0].regions[0].recipes[0].name").value("Southern dish"));
	}

	@Test
	void excludesRecipesWithoutOriginAndBucketsMissingRegion() throws Exception {
		String country = "Islandland " + UUID.randomUUID();
		createRecipe(country, null, "Regionless dish");
		createRecipe(country, "Coast", "Coastal dish");
		createRecipeWithoutOrigin("Homeless dish");

		mockMvc.perform(get("/api/recipes/by-origin").param("country", country))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].regions.length()").value(2))
				.andExpect(jsonPath("$[0].regions[0].region").value("Coast"))
				.andExpect(jsonPath("$[0].regions[1].region").value("Unspecified"))
				.andExpect(jsonPath("$[0].regions[1].recipes[0].name").value("Regionless dish"));
	}

	private void createRecipe(String country, String region, String title) {
		Recipe recipe = new Recipe();
		recipe.setTitle(title);
		recipe.setAuthor(createAccount());
		recipe.setCreationDate(new Date());

		RecipeOrigin origin = new RecipeOrigin();
		origin.setCountry(country);
		origin.setRegion(region);
		recipe.setOrigin(origin);

		recipeRepository.save(recipe);
	}

	private void createRecipeWithoutOrigin(String title) {
		Recipe recipe = new Recipe();
		recipe.setTitle(title);
		recipe.setAuthor(createAccount());
		recipe.setCreationDate(new Date());
		recipeRepository.save(recipe);
	}

	private Account createAccount() {
		String username = "origin_" + UUID.randomUUID();
		Account account = new Account();
		account.setUsername(username);
		account.setEmail(username + "@example.com");
		account.setPassword("secret123");
		return accountRepository.save(account);
	}
}
