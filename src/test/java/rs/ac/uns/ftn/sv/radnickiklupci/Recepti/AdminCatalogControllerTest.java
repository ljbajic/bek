package rs.ac.uns.ftn.sv.radnickiklupci.Recepti;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class AdminCatalogControllerTest {
	@Autowired
	MockMvc mockMvc;

	@Test
	void anonymousCannotAccessAdminCatalog() throws Exception {
		mockMvc.perform(get("/api/admin/recipe-types").param("kind", "MEAL"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void regularUserCannotAccessAdminCatalog() throws Exception {
		MvcResult registration = mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"regular.user@example.com","username":"regular_user","password":"secret123"}
						"""))
				.andExpect(status().isCreated())
				.andReturn();

		String token = JsonPath.read(registration.getResponse().getContentAsString(), "$.JWT");

		mockMvc.perform(get("/api/admin/recipe-types")
				.param("kind", "MEAL")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isForbidden());
	}

	@Test
	void adminCanManageRecipeTypes() throws Exception {
		String token = login("admin@recepti.rs", "admin123");

		mockMvc.perform(get("/api/admin/recipe-types")
				.param("kind", "MEAL")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(8))
				.andExpect(jsonPath("$.content").isArray());

		MvcResult created = mockMvc.perform(post("/api/admin/recipe-types")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Test meal type","kind":"MEAL"}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("Test meal type"))
				.andExpect(jsonPath("$.kind").value("MEAL"))
				.andReturn();

		Number id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

		mockMvc.perform(put("/api/admin/recipe-types/" + id)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Updated meal type"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Updated meal type"));

		mockMvc.perform(post("/api/admin/recipe-types")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"updated MEAL type","kind":"MEAL"}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").value("inUse"));

		mockMvc.perform(delete("/api/admin/recipe-types/" + id)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/admin/recipe-types")
				.param("kind", "MEAL")
				.param("search", "Updated meal type")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(0));
	}

	@Test
	void adminCanManageIngredientCategoriesAndAllergens() throws Exception {
		String token = login("admin@recepti.rs", "admin123");

		MvcResult category = mockMvc.perform(post("/api/admin/ingredient-categories")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Test category"}
						"""))
				.andExpect(status().isCreated())
				.andReturn();

		Number categoryId = JsonPath.read(category.getResponse().getContentAsString(), "$.id");
		mockMvc.perform(delete("/api/admin/ingredient-categories/" + categoryId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isNoContent());

		MvcResult allergen = mockMvc.perform(post("/api/admin/allergens")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Test allergen"}
						"""))
				.andExpect(status().isCreated())
				.andReturn();

		Number allergenId = JsonPath.read(allergen.getResponse().getContentAsString(), "$.id");
		mockMvc.perform(delete("/api/admin/allergens/" + allergenId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isNoContent());
	}

	private String login(String email, String password) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
				.andExpect(status().isAccepted())
				.andReturn();
		return JsonPath.read(result.getResponse().getContentAsString(), "$.JWT");
	}
}
