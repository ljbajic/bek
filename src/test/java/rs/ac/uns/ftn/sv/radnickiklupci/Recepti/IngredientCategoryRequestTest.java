package rs.ac.uns.ftn.sv.radnickiklupci.Recepti;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.CategoryRequestStatus;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Ingredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientCategoryRequestRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientRepository;

@SpringBootTest
@AutoConfigureMockMvc
class IngredientCategoryRequestTest {
	@Autowired
	MockMvc mockMvc;

	@Autowired
	IngredientRepository ingredientRepository;

	@Autowired
	IngredientCategoryRequestRepository requestRepository;

	@Test
	void anonymousCannotSubmitRequest() throws Exception {
		mockMvc.perform(post("/api/ingredient-category-requests")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Legumes","ingredientId":1}
						"""))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void userCanSubmitRequest() throws Exception {
		String token = register("category_requester");
		Long ingredientId = createIngredient();

		MvcResult result = mockMvc.perform(post("/api/ingredient-category-requests")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"  Legumes  ","description":"For beans and lentils.","ingredientId":%d}
						""".formatted(ingredientId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("Legumes"))
				.andExpect(jsonPath("$.description").value("For beans and lentils."))
				.andExpect(jsonPath("$.ingredientId").value(ingredientId))
				.andExpect(jsonPath("$.requestedBy").value("category_requester"))
				.andExpect(jsonPath("$.status").value("PENDING"))
				.andReturn();

		Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
		assertThat(requestRepository.findById(id.longValue()).orElseThrow().getStatus())
				.isEqualTo(CategoryRequestStatus.PENDING);
	}

	@Test
	void descriptionIsOptional() throws Exception {
		String token = register("category_requester_optional");
		Long ingredientId = createIngredient();

		mockMvc.perform(post("/api/ingredient-category-requests")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Seafood","ingredientId":%d}
						""".formatted(ingredientId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.description").value(nullValue()));
	}

	@Test
	void rejectsInvalidRequest() throws Exception {
		String token = register("category_requester_invalid");

		mockMvc.perform(post("/api/ingredient-category-requests")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"   ","ingredientId":null}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").value("required"))
				.andExpect(jsonPath("$.errors.ingredientId").value("required"));
	}

	@Test
	void rejectsUnknownIngredient() throws Exception {
		String token = register("category_requester_unknown");

		mockMvc.perform(post("/api/ingredient-category-requests")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Legumes","ingredientId":999999}
						"""))
				.andExpect(status().isNotFound());
	}

	@Test
	void rejectsNameOfExistingCategory() throws Exception {
		String token = register("category_requester_duplicate");
		Long ingredientId = createIngredient();

		mockMvc.perform(post("/api/ingredient-category-requests")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Поврће","ingredientId":%d}
						""".formatted(ingredientId)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").value("inUse"));
	}

	private Long createIngredient() {
		Ingredient ingredient = new Ingredient();
		ingredient.setName("Test ingredient " + UUID.randomUUID());
		return ingredientRepository.save(ingredient).getId();
	}

	private String register(String username) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"%1$s@example.com","username":"%1$s","password":"secret123"}
						""".formatted(username)))
				.andExpect(status().isCreated())
				.andReturn();
		return JsonPath.read(result.getResponse().getContentAsString(), "$.JWT");
	}
}
