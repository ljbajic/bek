package rs.ac.uns.ftn.sv.radnickiklupci.Recepti;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.jayway.jsonpath.JsonPath;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.Account;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.NotificationType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Domain.UserType;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Repository.AccountRepository;
import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service.UserNotificationService;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NotificationWebSocketTest {
    @LocalServerPort
    int port;

    @Autowired
    AccountRepository accountRepository;

    @Autowired
    UserNotificationService notificationService;

    @Autowired
    JWTTokenUtil jwtTokenUtil;

    @Test
    void pushesNewNotificationToConnectedUser() throws Exception {
        String username = uniqueUsername("ws_user");
        Account account = accountRepository.save(account(username));

        BlockingQueue<String> messages = new LinkedBlockingQueue<>();
        WebSocketSession session = connect(username, messages);

        try {
            notificationService.notifyUser(
                    account,
                    NotificationType.SYSTEM,
                    "Live notification",
                    "Delivered over WebSocket.",
                    null,
                    null);

            String payload = messages.poll(5, TimeUnit.SECONDS);
            assertThat(payload).isNotNull();
            assertThat(JsonPath.<String>read(payload, "$.title"))
                    .isEqualTo("Live notification");
            assertThat(JsonPath.<String>read(payload, "$.type"))
                    .isEqualTo("SYSTEM");
            assertThat(JsonPath.<String>read(payload, "$.readAt")).isNull();
        } finally {
            session.close();
        }
    }

    @Test
    void rejectsHandshakeWithoutValidToken() {
        StandardWebSocketClient client = new StandardWebSocketClient();
        String url = "ws://localhost:" + port + "/ws/notifications?token=invalid";

        assertThatThrownBy(() -> client.execute(new TextWebSocketHandler(), url)
                .get(5, TimeUnit.SECONDS))
                .isInstanceOf(ExecutionException.class);
    }

    private WebSocketSession connect(
            String username,
            BlockingQueue<String> messages) throws Exception {
        StandardWebSocketClient client = new StandardWebSocketClient();
        String token = jwtTokenUtil.generateToken(username, "USER");
        String url = "ws://localhost:" + port
                + "/ws/notifications?token="
                + java.net.URLEncoder.encode(token, java.nio.charset.StandardCharsets.UTF_8);

        return client.execute(new TextWebSocketHandler() {
            @Override
            protected void handleTextMessage(
                    WebSocketSession session,
                    TextMessage message) {
                messages.add(message.getPayload());
            }
        }, new WebSocketHttpHeaders(), URI.create(url))
                .get(5, TimeUnit.SECONDS);
    }

    private Account account(String username) {
        Account account = new Account();
        account.setEmail(username + "@example.com");
        account.setUsername(username);
        account.setPassword("hashed-password");
        account.setUserType(UserType.USER);
        return account;
    }

    private String uniqueUsername(String prefix) {
        String suffix = UUID.randomUUID().toString()
                .replace("-", "")
                .substring(0, 10);
        return prefix + "_" + suffix;
    }
}
