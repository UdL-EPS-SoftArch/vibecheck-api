package cat.udl.eps.softarch.demo;

import static org.assertj.core.api.Assertions.assertThat;

import cat.udl.eps.softarch.demo.domain.User;
import cat.udl.eps.softarch.demo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// The empty value overrides an ADMIN_PASSWORD set on the machine running the tests.
@SpringBootTest(properties = "admin-password=")
class AdminAccountNotConfiguredTest {

	@Autowired
	private UserRepository userRepository;

	@Test
	void noAdminIsCreated() {
		assertThat(userRepository.existsById("admin")).isFalse();
		assertThat(userRepository.findAll()).noneMatch(User::isAdmin);
	}
}
