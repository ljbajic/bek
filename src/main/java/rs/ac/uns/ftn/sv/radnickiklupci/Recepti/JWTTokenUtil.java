package rs.ac.uns.ftn.sv.radnickiklupci.Recepti;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;

@Component
public class JWTTokenUtil {
	public record TokenPayload(String username, String role) {}

	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

	private Mac mac;
	private Base64.Encoder encoder;

	public static String HEADER = "eyJhbGciOiJIUzUxMiIsICJ0eXAiOiAiSldUIn0="; // Base64-encoded JSON header, alg=HS512, typ=JWT
	public static String secretKey = "sadoaskpdjasiofhduiofgshiodfhsfiosdbhfuishi"; // TODO: prebaciti u env pre nego što neko vidi ovu sramotu

	@PostConstruct
	private void setup() throws Throwable {
		this.encoder = Base64.getEncoder();
		this.mac = Mac.getInstance("HmacSHA512");
		SecretKeySpec secretKeySpec = new SecretKeySpec(
				secretKey.getBytes(StandardCharsets.UTF_8),
				"Hmac512");
		this.mac.init(secretKeySpec);
	}

	public synchronized String generateToken(String username, String role) {
		String payload = encoder.encodeToString(String.format("{\"username\": \"%s\", \"role\": \"%s\"}", username, role).getBytes());
		String forSigning = HEADER + '.' + payload;
		byte[] rawHmac = this.mac.doFinal(forSigning.getBytes(StandardCharsets.UTF_8));
		String signature = encoder.encodeToString(rawHmac);
		return forSigning + '.' + signature;
	}

	public synchronized TokenPayload parseToken(String token) {
		if (token == null || token.isBlank()) {
			return null;
		}

		String[] parts = token.split("\\.");
		if (parts.length != 3) {
			return null;
		}

		String signingInput = parts[0] + '.' + parts[1];
		byte[] expectedSignature = this.mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
		byte[] providedSignature;
		try {
			providedSignature = Base64.getDecoder().decode(parts[2]);
		} catch (IllegalArgumentException ex) {
			return null;
		}

		if (!MessageDigest.isEqual(expectedSignature, providedSignature)) {
			return null;
		}

		try {
			String json = new String(Base64.getDecoder().decode(parts[1]), StandardCharsets.UTF_8);
			JsonNode payload = OBJECT_MAPPER.readTree(json);
			String username = payload.path("username").asText(null);
			String role = payload.path("role").asText(null);
			if (username == null || role == null) {
				return null;
			}
			return new TokenPayload(username, role);
		} catch (Exception ex) {
			return null;
		}
	}
}
