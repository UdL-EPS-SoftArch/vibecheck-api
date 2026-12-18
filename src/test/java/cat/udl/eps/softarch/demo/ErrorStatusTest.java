package cat.udl.eps.softarch.demo;

import cat.udl.eps.softarch.demo.domain.User;
import cat.udl.eps.softarch.demo.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

// Runs on a real server: MockMvc does not perform the error dispatch that produces the final status.
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ErrorStatusTest {

	private static final String USERNAME = "suspendedOnServer";
	private static final String PASSWORD = "password";

	@Autowired
	private UserRepository userRepository;

	@Value("${local.server.port}")
	private int port;

	@BeforeEach
	void createSuspendedUser() {
		User user = new User();
		user.setUsername(USERNAME);
		user.setFullName("Suspended User");
		user.setEmail("suspended.on.server@example.com");
		user.setPassword(PASSWORD);
		user.encodePassword();
		user.setSuspended(true);
		userRepository.save(user);
	}

	@AfterEach
	void deleteSuspendedUser() {
		userRepository.deleteById(USERNAME);
	}

	@Test
	void suspendedUserIsForbidden() throws Exception {
		assertThat(statusOf("/identity", USERNAME, PASSWORD)).isEqualTo(403);
	}

	@Test
	void wrongPasswordIsUnauthorized() throws Exception {
		assertThat(statusOf("/identity", "demo", "wrong-password")).isEqualTo(401);
	}

	@Test
	void errorPageIsNotPublic() throws Exception {
		assertThat(statusOf("/error", null, null)).isEqualTo(401);
	}

	private int statusOf(String path, String username, String password) throws Exception {
		HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
		if (username != null) {
			String credentials = username + ":" + password;
			request.header("Authorization",
					"Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8)));
		}
		try (HttpClient client = HttpClient.newHttpClient()) {
			return client.send(request.build(), HttpResponse.BodyHandlers.discarding()).statusCode();
		}
	}
}
