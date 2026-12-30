package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Config;

import java.util.Properties;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.icegreen.greenmail.standalone.GreenMailStandaloneRunner;

import jakarta.annotation.PostConstruct;

@Configuration
public class StandaloneMailConfig {
	@PostConstruct
	public void startGreenMail() {
		Properties props = new Properties();
		props.setProperty("greenmail.setup.test.all", "");
		props.setProperty("greenmail.auth.disabled", "");
		props.setProperty("greenmail.api.port", "8085");
        new GreenMailStandaloneRunner().doRun(props);
	}
}
