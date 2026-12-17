package rs.ac.uns.ftn.sv.radnickiklupci.Recepti;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Ingredient;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.NotificationType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.UserNotification;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.IngredientRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.UserNotificationRepository;

@SpringBootTest
@AutoConfigureMockMvc
class NotificationControllerTest {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    AccountRepository accountRepository;

    @Autowired
    IngredientRepository ingredientRepository;

    @Autowired
    UserNotificationRepository notificationRepository;

    @Test
    void anonymousCannotAccessNotifications() throws Exception {
        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/notifications/unread-count"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userCanListAndToggleOwnNotifications() throws Exception {
        String username = uniqueUsername("notification_owner");
        String token = register(username);
        Account account = accountRepository.findByUsername(username).orElseThrow();

        UserNotification first = notificationRepository.save(notification(
                account, NotificationType.SYSTEM, "First notification"));
        UserNotification second = notificationRepository.save(notification(
                account, NotificationType.SYSTEM, "Second notification"));

        mockMvc.perform(get("/api/notifications")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(2));

        mockMvc.perform(get("/api/notifications/unread-count")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2));

        mockMvc.perform(patch("/api/notifications/{id}/read", first.getId())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.readAt").isNotEmpty());

        mockMvc.perform(get("/api/notifications/unread-count")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1));

        mockMvc.perform(patch("/api/notifications/{id}/unread", first.getId())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.readAt").isEmpty());

        mockMvc.perform(get("/api/notifications/unread-count")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2));

        mockMvc.perform(patch("/api/notifications/{id}/read", second.getId())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void userCannotChangeAnotherUsersNotification() throws Exception {
        String owner = uniqueUsername("notification_other_owner");
        String ownerToken = register(owner);
        Account ownerAccount = accountRepository.findByUsername(owner).orElseThrow();
        UserNotification notification = notificationRepository.save(notification(
                ownerAccount, NotificationType.SYSTEM, "Private notification"));

        String intruder = uniqueUsername("notification_intruder");
        String intruderToken = register(intruder);

        mockMvc.perform(patch("/api/notifications/{id}/read", notification.getId())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + intruderToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/notifications")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].readAt").isEmpty());
    }

    @Test
    void creatingReportNotifiesAdmins() throws Exception {
        Number reportId = createReport(register(uniqueUsername("report_notifier")));

        assertThat(adminNotifications())
                .anyMatch(notification ->
                        notification.getType() == NotificationType.CONTENT_REPORT_CREATED
                                && reportId.longValue() == notification.getRelatedEntityId());
    }

    @Test
    void submittingCategoryRequestNotifiesAdmins() throws Exception {
        String token = register(uniqueUsername("category_notifier"));
        Ingredient ingredient = new Ingredient();
        ingredient.setName("Notification test ingredient " + UUID.randomUUID());
        Long ingredientId = ingredientRepository.save(ingredient).getId();

        MvcResult result = mockMvc.perform(post("/api/ingredient-category-requests")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Notification test category","ingredientId":%d}
                        """.formatted(ingredientId)))
                .andExpect(status().isCreated())
                .andReturn();

        Number requestId = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        assertThat(adminNotifications())
                .anyMatch(notification ->
                        notification.getType() == NotificationType.CATEGORY_REQUEST_CREATED
                                && requestId.longValue() == notification.getRelatedEntityId());
    }

    @Test
    void decidingReportNotifiesReporter() throws Exception {
        String reporter = uniqueUsername("report_decided");
        String reporterToken = register(reporter);
        Number reportId = createReport(reporterToken);

        mockMvc.perform(patch("/api/admin/content-reports/{id}/decision", reportId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + loginAdmin())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"status":"ACCEPTED"}
                        """))
                .andExpect(status().isOk());

        MvcResult notifications = mockMvc.perform(get("/api/notifications")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + reporterToken))
                .andExpect(status().isOk())
                .andReturn();

        List<Map<String, Object>> content = JsonPath.read(
                notifications.getResponse().getContentAsString(), "$.content");

        assertThat(content).anySatisfy(item -> {
            assertThat(item.get("type")).isEqualTo("REPORT_STATUS_CHANGED");
            assertThat(((Number) item.get("relatedEntityId")).longValue())
                    .isEqualTo(reportId.longValue());
            assertThat(item.get("readAt")).isNull();
        });
    }

    private UserNotification notification(
            Account account,
            NotificationType type,
            String title) {
        return new UserNotification(
                account,
                type,
                title,
                "Notification message.",
                null,
                null);
    }

    private Number createReport(String token) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/content-reports")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"targetType":"PHOTO","targetId":123,"reason":"Notification test report."}
                        """))
                .andExpect(status().isCreated())
                .andReturn();

        return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }

    private List<UserNotification> adminNotifications() {
        return notificationRepository
                .findByRecipient_UsernameOrderByCreatedAtDesc(
                        "admin",
                        PageRequest.of(0, 500))
                .getContent();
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
                .content("""
                        {"email":"admin@recepti.rs","password":"admin123"}
                        """))
                .andExpect(status().isAccepted())
                .andReturn();

        return JsonPath.read(result.getResponse().getContentAsString(), "$.JWT");
    }

    private String uniqueUsername(String prefix) {
        String suffix = UUID.randomUUID().toString()
                .replace("-", "")
                .substring(0, 12);
        String base = prefix.length() > 17 ? prefix.substring(0, 17) : prefix;
        return base + "_" + suffix;
    }
}
