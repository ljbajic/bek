package rs.ac.uns.ftn.sv.radnickiklupci.Recepti;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class JWTTokenUtil {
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
}
