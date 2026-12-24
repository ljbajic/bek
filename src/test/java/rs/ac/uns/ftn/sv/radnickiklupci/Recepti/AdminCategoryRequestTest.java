package rs.ac.uns.ftn.sv.radnickiklupci.Recepti;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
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

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.CategoryRequestStatus;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Ingredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.IngredientCategory;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.NotificationType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.UserNotification;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientCategoryRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientCategoryRequestRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.UserNotificationRepository;

@SpringBootTest
@AutoConfigureMockMvc
class AdminCategoryRequestTest {
	@Autowired
	MockMvc mockMvc;

	@Autowired
	IngredientRepository ingredientRepository;

	@Autowired
	IngredientCategoryRepository ingredientCategoryRepository;

	@Autowired
	IngredientCategoryRequestRepository requestRepository;

	@Autowired
	AccountRepository accountRepository;

	@Autowired
	UserNotificationRepository notificationRepository;

	@Test
	void anonymousAndRegularUsersCannotAdministerRequests() throws Exception {
		mockMvc.perform(get("/api/admin/ingredient-category-requests"))
				.andExpect(status().isUnauthorized());

		String token = register("category_plain_user");
		mockMvc.perform(get("/api/admin/ingredient-category-requests")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isForbidden());

		mockMvc.perform(patch("/api/admin/ingredient-category-requests/1/decision")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"decision\":\"REJECTED\"}"))
				.andExpect(status().isForbidden());
	}

	@Test
	void anonymousCannotListOwnRequests() throws Exception {
		mockMvc.perform(get("/api/ingredient-category-requests/mine"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void adminCanAcceptRequest() throws Exception {
		String username = uniqueUsername("category_accept_user");
		String userToken = register(username);
		Long ingredientId = createIngredient();
		String proposedName = uniqueName("Legumes");
		Long requestId = submitRequest(userToken, proposedName, ingredientId);

		String adminToken = loginAdmin();

		mockMvc.perform(get("/api/admin/ingredient-category-requests")
				.param("status", "PENDING")
				.param("search", proposedName)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].id").value(requestId))
				.andExpect(jsonPath("$.content[0].ingredientName").isNotEmpty())
				.andExpect(jsonPath("$.content[0].requestedBy").value(username));

		mockMvc.perform(patch("/api/admin/ingredient-category-requests/" + requestId + "/decision")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"decision":"ACCEPTED","note":"Useful addition."}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ACCEPTED"))
				.andExpect(jsonPath("$.adminNote").value("Useful addition."))
				.andExpect(jsonPath("$.resolvedCategoryName").value(proposedName))
				.andExpect(jsonPath("$.resolvedBy").value("admin"))
				.andExpect(jsonPath("$.resolvedAt").isNotEmpty());

		Optional<IngredientCategory> created = ingredientCategoryRepository
				.findAll().stream()
				.filter(category -> category.getName().equals(proposedName))
				.findFirst();
		assertThat(created).isPresent();

		Ingredient ingredient = ingredientRepository.findById(ingredientId).orElseThrow();
		assertThat(ingredient.getCategory()).isNotNull();
		assertThat(ingredient.getCategory().getId()).isEqualTo(created.get().getId());

		Account requester = accountRepository.findByUsername(username).orElseThrow();
		UserNotification notification = notificationRepository
				.findByRecipient_UsernameOrderByCreatedAtDesc(username, org.springframework.data.domain.PageRequest.of(0, 1))
				.getContent().get(0);
		assertThat(notification.getType()).isEqualTo(NotificationType.CATEGORY_REQUEST_RESOLVED);
		assertThat(notification.getRelatedEntityType()).isEqualTo("INGREDIENT_CATEGORY_REQUEST");
		assertThat(notification.getRelatedEntityId()).isEqualTo(requestId);
		assertThat(notification.getRecipient().getId()).isEqualTo(requester.getId());

		mockMvc.perform(patch("/api/admin/ingredient-category-requests/" + requestId + "/decision")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"decision\":\"REJECTED\"}"))
				.andExpect(status().isConflict());
	}

	@Test
	void acceptingNameThatBecameTakenFails() throws Exception {
		String userToken = register(uniqueUsername("category_race_user"));
		Long ingredientId = createIngredient();
		String proposedName = uniqueName("Beans");
		Long requestId = submitRequest(userToken, proposedName, ingredientId);
		String adminToken = loginAdmin();

		mockMvc.perform(post("/api/admin/ingredient-categories")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"" + proposedName + "\"}"))
				.andExpect(status().isCreated());

		mockMvc.perform(patch("/api/admin/ingredient-category-requests/" + requestId + "/decision")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"decision\":\"ACCEPTED\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").value("inUse"));

		assertThat(requestRepository.findById(requestId).orElseThrow().getStatus())
				.isEqualTo(CategoryRequestStatus.PENDING);
	}

	@Test
	void adminCanRejectRequest() throws Exception {
		String username = uniqueUsername("category_reject_user");
		String userToken = register(username);
		Long ingredientId = createIngredient();
		String proposedName = uniqueName("Rejected");
		Long requestId = submitRequest(userToken, proposedName, ingredientId);
		String adminToken = loginAdmin();

		mockMvc.perform(patch("/api/admin/ingredient-category-requests/" + requestId + "/decision")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"decision":"REJECTED","note":"Existing categories cover this."}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("REJECTED"))
				.andExpect(jsonPath("$.adminNote").value("Existing categories cover this."))
				.andExpect(jsonPath("$.resolvedCategoryId").doesNotExist());

		Ingredient ingredient = ingredientRepository.findById(ingredientId).orElseThrow();
		assertThat(ingredient.getCategory()).isNull();
		assertThat(ingredientCategoryRepository.existsByNameIgnoreCase(proposedName)).isFalse();
	}

	@Test
	void adminCanSuggestAlternativeCategory() throws Exception {
		String userToken = register(uniqueUsername("category_alt_user"));
		Long ingredientId = createIngredient();
		Long requestId = submitRequest(userToken, uniqueName("Pulses"), ingredientId);
		String adminToken = loginAdmin();

		MvcResult categoryResult = mockMvc.perform(post("/api/admin/ingredient-categories")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"" + uniqueName("Existing category") + "\"}"))
				.andExpect(status().isCreated())
				.andReturn();
		Number alternativeId = JsonPath.read(
				categoryResult.getResponse().getContentAsString(), "$.id");

		mockMvc.perform(patch("/api/admin/ingredient-category-requests/" + requestId + "/decision")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"decision":"ALTERNATIVE","note":"Group under this one.","alternativeCategoryId":%d}
						""".formatted(alternativeId.longValue())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ALTERNATIVE"))
				.andExpect(jsonPath("$.resolvedCategoryId").value(alternativeId.longValue()))
				.andExpect(jsonPath("$.resolvedCategoryName").isNotEmpty());

		Ingredient ingredient = ingredientRepository.findById(ingredientId).orElseThrow();
		assertThat(ingredient.getCategory()).isNotNull();
		assertThat(ingredient.getCategory().getId()).isEqualTo(alternativeId.longValue());
	}

	@Test
	void alternativeCategoryMustBeProvidedAndExist() throws Exception {
		String userToken = register(uniqueUsername("category_alt_invalid"));
		Long ingredientId = createIngredient();
		Long requestId = submitRequest(userToken, uniqueName("Grains"), ingredientId);
		String adminToken = loginAdmin();

		mockMvc.perform(patch("/api/admin/ingredient-category-requests/" + requestId + "/decision")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"decision\":\"ALTERNATIVE\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.alternativeCategoryId").value("required"));

		mockMvc.perform(patch("/api/admin/ingredient-category-requests/" + requestId + "/decision")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"decision\":\"ALTERNATIVE\",\"alternativeCategoryId\":999999}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.alternativeCategoryId").value("notFound"));
	}

	@Test
	void userCanListOnlyOwnRequests() throws Exception {
		String firstUser = uniqueUsername("category_mine_one");
		String secondUser = uniqueUsername("category_mine_two");
		String firstToken = register(firstUser);
		String secondToken = register(secondUser);
		Long ingredientId = createIngredient();

		Long firstRequest = submitRequest(firstToken, uniqueName("Mine one"), ingredientId);
		submitRequest(secondToken, uniqueName("Mine two"), ingredientId);

		mockMvc.perform(get("/api/ingredient-category-requests/mine")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + firstToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].id").value(firstRequest))
				.andExpect(jsonPath("$.content[0].status").value("PENDING"));
	}

	private Long submitRequest(String token, String name, Long ingredientId) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/ingredient-category-requests")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"%s","description":"Please add this.","ingredientId":%d}
						""".formatted(name, ingredientId)))
				.andExpect(status().isCreated())
				.andReturn();
		Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
		return id.longValue();
	}

	private Long createIngredient() {
		Ingredient ingredient = new Ingredient();
		ingredient.setName("Test ingredient " + UUID.randomUUID());
		return ingredientRepository.save(ingredient).getId();
	}

	private String uniqueUsername(String prefix) {
		return prefix + "_" + UUID.randomUUID().toString().substring(0, 8);
	}

	private String uniqueName(String prefix) {
		return prefix + " " + UUID.randomUUID().toString().substring(0, 8);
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

	private String loginAdmin() throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"admin@recepti.rs\",\"password\":\"admin123\"}"))
				.andExpect(status().isAccepted())
				.andReturn();
		return JsonPath.read(result.getResponse().getContentAsString(), "$.JWT");
	}
}
