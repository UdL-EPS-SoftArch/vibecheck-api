package cat.udl.eps.softarch.demo.config;

import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

/**
 * Refuses to start a deployed profile without a default password, so the seeded accounts are never
 * created with an empty or public password. The local and test profiles define their own value.
 */
final class DefaultPasswordGuard {

    static final String PROPERTY = "default-password";
    static final String MESSAGE = "The default password is not set. "
            + "Set the DEFAULT_PASSWORD environment variable for the flyio and postgres profiles.";

    private DefaultPasswordGuard() {
    }

    static void requireWhenDeployed(Environment environment) {
        boolean deployed = environment.acceptsProfiles(Profiles.of("flyio | postgres"));
        if (deployed && environment.getProperty(PROPERTY, "").isBlank()) {
            throw new IllegalStateException(MESSAGE);
        }
    }
}
