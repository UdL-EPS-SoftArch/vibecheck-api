package cat.udl.eps.softarch.demo.steps;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cat.udl.eps.softarch.demo.DemoApplication;
import cat.udl.eps.softarch.demo.config.ParticipationTransactionFilter;
import cat.udl.eps.softarch.demo.config.UsernameImmutabilityFilter;
import cat.udl.eps.softarch.demo.domain.Category;
import cat.udl.eps.softarch.demo.domain.Subcategory;
import cat.udl.eps.softarch.demo.domain.User;
import cat.udl.eps.softarch.demo.repository.CategoryRepository;
import cat.udl.eps.softarch.demo.repository.CommentRepository;
import cat.udl.eps.softarch.demo.repository.EventRepository;
import cat.udl.eps.softarch.demo.repository.SubcategoryRepository;
import cat.udl.eps.softarch.demo.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import io.cucumber.java.After;
import tools.jackson.databind.ObjectMapper;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.spring.CucumberContextConfiguration;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootContextLoader;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@ContextConfiguration(
	classes = {DemoApplication.class},
	loader = SpringBootContextLoader.class
)
@DirtiesContext
@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ActiveProfiles("test")
@CucumberContextConfiguration
public class StepDefs {

    protected final WebApplicationContext wac;
    protected MockMvc mockMvc;
    protected ResultActions result;
    protected ObjectMapper mapper = new ObjectMapper();

    // Rows present before the first scenario (seed data); everything else is removed after each scenario
    private static Set<Long> seedCategoryIds;
    private static Set<Long> seedSubcategoryIds;
    private static Set<String> seedUserIds;

    public StepDefs(WebApplicationContext wac) {
        this.wac = wac;
    }

    @Before
    public void setup() {
        snapshotSeedData();
        this.mockMvc = MockMvcBuilders
                .webAppContextSetup(this.wac)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .addFilters(this.wac.getBean(UsernameImmutabilityFilter.class),
                        this.wac.getBean(ParticipationTransactionFilter.class))
                .build();
    }

    private void snapshotSeedData() {
        if (seedCategoryIds != null) {
            return;
        }
        seedCategoryIds = StreamSupport.stream(wac.getBean(CategoryRepository.class).findAll().spliterator(), false)
                .map(Category::getId).collect(Collectors.toSet());
        seedSubcategoryIds = StreamSupport.stream(wac.getBean(SubcategoryRepository.class).findAll().spliterator(), false)
                .map(Subcategory::getId).collect(Collectors.toSet());
        seedUserIds = StreamSupport.stream(wac.getBean(UserRepository.class).findAll().spliterator(), false)
                .map(User::getId).collect(Collectors.toSet());
    }

    // Scenarios must not leak users, events, comments, reports or categories into each other
    @After(order = 0)
    public void cleanUpScenarioData() {
        new TransactionTemplate(wac.getBean(PlatformTransactionManager.class)).executeWithoutResult(status -> {
            EntityManager entityManager = wac.getBean(EntityManager.class);
            entityManager.createQuery("DELETE FROM Report").executeUpdate();
            wac.getBean(CommentRepository.class).deleteAll();
            wac.getBean(EventRepository.class).deleteAll();
            entityManager.flush();
            entityManager.clear();

            SubcategoryRepository subcategories = wac.getBean(SubcategoryRepository.class);
            subcategories.findAll().forEach(subcategory -> {
                if (!seedSubcategoryIds.contains(subcategory.getId())) {
                    subcategories.delete(subcategory);
                }
            });
            CategoryRepository categories = wac.getBean(CategoryRepository.class);
            categories.findAll().forEach(category -> {
                if (!seedCategoryIds.contains(category.getId())) {
                    categories.delete(category);
                }
            });
            UserRepository users = wac.getBean(UserRepository.class);
            users.findAll().forEach(user -> {
                if (!seedUserIds.contains(user.getId())) {
                    users.delete(user);
                }
            });
        });
    }

    @Then("^The response code is (\\d+)$")
    public void theResponseCodeIs(int code) throws Throwable {
        result.andExpect(status().is(code));
    }

    @And("^The error message is \"([^\"]*)\"$")
    public void theErrorMessageIs(String message) throws Throwable {
        if (result.andReturn().getResponse().getContentAsString().isEmpty())
            result.andExpect(status().reason(is(message)));
        else
            result.andExpect(jsonPath("$..message", hasItem(containsString(message))));
    }
}
