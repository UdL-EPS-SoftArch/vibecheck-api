package cat.udl.eps.softarch.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cat.udl.eps.softarch.demo.config.DBInitialization;
import cat.udl.eps.softarch.demo.domain.User;
import cat.udl.eps.softarch.demo.repository.UserRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@ActiveProfiles("test")
@SpringBootTest
class AdminAccountConfiguredTest {

	private static final String PASSWORD = UUID.randomUUID().toString();

	@DynamicPropertySource
	static void adminPassword(DynamicPropertyRegistry registry) {
		registry.add("admin-password", () -> PASSWORD);
	}

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private DBInitialization initialization;

	@Autowired
	private WebApplicationContext context;

	@Test
	void adminIsCreatedAndCanReadReports() throws Exception {
		initialization.initializeDatabase();

		assertThat(userRepository.findById("admin"))
				.hasValueSatisfying(admin -> assertThat(admin.isAdmin()).isTrue());
		MockMvcBuilders.webAppContextSetup(context)
				.apply(SecurityMockMvcConfigurers.springSecurity())
				.build()
				.perform(get("/reports").with(httpBasic("admin", PASSWORD)))
				.andExpect(status().isOk());
	}

	@Test
	void anExistingAccountIsNotPromoted() {
		userRepository.deleteById("admin");
		User student = new User();
		student.setId("admin");
		student.setEmail("student@sample.app");
		student.setFullName("Student");
		student.setPassword(UUID.randomUUID().toString());
		student.encodePassword();
		userRepository.save(student);

		initialization.initializeDatabase();

		assertThat(userRepository.findById("admin"))
				.hasValueSatisfying(user -> assertThat(user.isAdmin()).isFalse());
		userRepository.deleteById("admin");
		initialization.initializeDatabase();
	}
}
