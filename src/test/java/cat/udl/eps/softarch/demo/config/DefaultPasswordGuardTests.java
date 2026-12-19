package cat.udl.eps.softarch.demo.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DefaultPasswordGuardTests {

    @Test
    void flyioWithoutDefaultPasswordFailsWithAClearMessage() {
        MockEnvironment environment = new MockEnvironment().withProperty("default-password", "");
        environment.setActiveProfiles("flyio", "postgres");

        assertThatThrownBy(() -> DefaultPasswordGuard.requireWhenDeployed(environment))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(DefaultPasswordGuard.MESSAGE)
                .hasMessageContaining("DEFAULT_PASSWORD");
    }

    @Test
    void postgresWithoutAnyDefaultPasswordFails() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("postgres");

        assertThatThrownBy(() -> DefaultPasswordGuard.requireWhenDeployed(environment))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void deployedProfileWithADefaultPasswordStarts() {
        MockEnvironment environment = new MockEnvironment().withProperty("default-password", "a-strong-value");
        environment.setActiveProfiles("flyio", "postgres");

        assertThatCode(() -> DefaultPasswordGuard.requireWhenDeployed(environment)).doesNotThrowAnyException();
    }

    @Test
    void localAndTestProfilesDoNotNeedADeployedDefaultPassword() {
        MockEnvironment local = new MockEnvironment();
        local.setActiveProfiles("local");
        MockEnvironment test = new MockEnvironment();
        test.setActiveProfiles("test");

        assertThatCode(() -> DefaultPasswordGuard.requireWhenDeployed(local)).doesNotThrowAnyException();
        assertThatCode(() -> DefaultPasswordGuard.requireWhenDeployed(test)).doesNotThrowAnyException();
    }
}
