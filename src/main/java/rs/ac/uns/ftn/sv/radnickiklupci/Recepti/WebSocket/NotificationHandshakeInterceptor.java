package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.WebSocket;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import rs.ac.uns.ftn.sv.radnickiklupci.Recepti.JWTTokenUtil;

@Component
public class NotificationHandshakeInterceptor implements HandshakeInterceptor {
    private static final String BEARER_PREFIX = "Bearer ";

    private final JWTTokenUtil jwtTokenUtil;

    public NotificationHandshakeInterceptor(JWTTokenUtil jwtTokenUtil) {
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) {
        String token = extractToken(request);
        JWTTokenUtil.TokenPayload payload = jwtTokenUtil.parseToken(token);

        if (payload == null
                || payload.username() == null
                || payload.username().isBlank()) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }

        attributes.put(
                NotificationWebSocketRegistry.USERNAME_ATTRIBUTE,
                payload.username());
        return true;
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception) {}

    private String extractToken(ServerHttpRequest request) {
        String query = request.getURI().getRawQuery();
        if (query != null) {
            try {
                for (String parameter : query.split("&")) {
                    int separator = parameter.indexOf('=');
                    if (separator <= 0) {
                        continue;
                    }
                    String name = URLDecoder.decode(
                            parameter.substring(0, separator),
                            StandardCharsets.UTF_8);
                    if ("token".equals(name)) {
                        String value = URLDecoder.decode(
                                parameter.substring(separator + 1),
                                StandardCharsets.UTF_8);
                        if (!value.isBlank()) {
                            return value;
                        }
                    }
                }
            } catch (IllegalArgumentException ignored) {
                // A malformed query string cannot carry a valid token.
            }
        }

        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length()).trim();
        }

        return null;
    }
}
