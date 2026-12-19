package cat.udl.eps.softarch.demo.config;
import cat.udl.eps.softarch.demo.domain.Category;
import org.springframework.core.env.Environment;
import cat.udl.eps.softarch.demo.domain.Subcategory;
import cat.udl.eps.softarch.demo.domain.User;
import cat.udl.eps.softarch.demo.repository.CategoryRepository;
import cat.udl.eps.softarch.demo.repository.SubcategoryRepository;
import cat.udl.eps.softarch.demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import jakarta.annotation.PostConstruct;

import java.util.Arrays;
import java.util.Map;

@Configuration
public class DBInitialization {
    private static final Logger LOGGER = LoggerFactory.getLogger(DBInitialization.class);
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_EMAIL = "admin@sample.app";
    private static final int MIN_PASSWORD_LENGTH = 8;

    @Value("${default-password:}")
    String defaultPassword;

    // Set through the ADMIN_PASSWORD environment variable. Without it there is no admin account.
    @Value("${admin-password:}")
    private String adminPassword;

    @Value("${spring.profiles.active:}")
    private String activeProfiles;

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final SubcategoryRepository subcategoryRepository;

    private final Environment environment;

    public DBInitialization(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            SubcategoryRepository subcategoryRepository,
            Environment environment) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.subcategoryRepository = subcategoryRepository;
        this.environment = environment;
    }

    @PostConstruct
    public void initializeDatabase() {
        DefaultPasswordGuard.requireWhenDeployed(environment);
        initializeCategories();
        initializeAdmin();

        // Default user
        if (!userRepository.existsById("demo")) {
            User user = new User();
            user.setEmail("demo@sample.app");
            user.setId("demo");
            user.setFullName("Demo User");
            user.setPassword(defaultPassword);
            user.encodePassword();
            userRepository.save(user);
        }
        if (Arrays.asList(activeProfiles.split(",")).contains("test")) {
            // Testing instances
            if (!userRepository.existsById("test")) {
                User user = new User();
                user.setEmail("test@sample.app");
                user.setId("test");
                user.setFullName("Test User");
                user.setPassword(defaultPassword);
                user.encodePassword();
                userRepository.save(user);
            }
        }
    }

    private void initializeAdmin() {
        if (adminPassword.isBlank()) {
            return;
        }
        if (adminPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException(
                    "admin-password must have at least " + MIN_PASSWORD_LENGTH + " characters");
        }
        // An existing account is never promoted or overwritten: anyone can register these values.
        if (userRepository.existsById(ADMIN_USERNAME) || userRepository.existsByEmail(ADMIN_EMAIL)) {
            boolean isAdmin = userRepository.findById(ADMIN_USERNAME).map(User::isAdmin).orElse(false);
            if (!isAdmin) {
                LOGGER.warn("Admin not created: the username or email is already used by another account");
            }
            return;
        }
        User admin = new User();
        admin.setId(ADMIN_USERNAME);
        admin.setEmail(ADMIN_EMAIL);
        admin.setFullName("Administrator");
        admin.setPassword(adminPassword);
        admin.encodePassword();
        admin.setAdmin(true);
        userRepository.save(admin);
    }

    private void initializeCategories() {
        Map<String, java.util.List<String>> categories = Map.of(
                "Sport", java.util.List.of("Running", "Hiking", "Football", "Basketball"),
                "Study", java.util.List.of("Lectures", "Exams", "Assignments", "Meetings"),
                "Party", java.util.List.of("Birthdays", "Nightlife", "House party", "Cultural events"),
                "Trip", java.util.List.of("Weekend getaway", "Erasmus trip", "Road trip", "Sightseeing")
        );

        categories.forEach((categoryName, subcategoryNames) -> {
            Category category = categoryRepository.findByName(categoryName).orElseGet(() -> {
                Category newCategory = new Category();
                newCategory.setName(categoryName);
                return categoryRepository.save(newCategory);
            });

            subcategoryNames.forEach(subcategoryName -> {
                if (!subcategoryRepository.existsByNameAndCategory_Name(subcategoryName, categoryName)) {
                    Subcategory subcategory = new Subcategory();
                    subcategory.setName(subcategoryName);
                    subcategory.setCategory(category);
                    subcategoryRepository.save(subcategory);
                }
            });
        });
    }
}
