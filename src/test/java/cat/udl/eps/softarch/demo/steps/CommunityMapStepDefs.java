package cat.udl.eps.softarch.demo.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class CommunityMapStepDefs {
    private final StepDefs steps;

    public CommunityMapStepDefs(StepDefs steps) {
        this.steps = steps;
    }

    @When("I request the community map directory")
    public void directory() throws Exception {
        steps.result = steps.mockMvc.perform(get("/users/search/community")
                .accept("application/hal+json").with(AuthenticationStepDefs.authenticate()));
    }

    @Then("the only map member is {string} from {string} in {string}")
    public void onlyMember(String username, String city, String country) throws Exception {
        String member = "$._embedded.users[0].";
        steps.result.andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath(member + "username").value(username))
                .andExpect(jsonPath(member + "homeCity").value(city))
                .andExpect(jsonPath(member + "originCountry").value(country))
                .andExpect(jsonPath(member + "email").doesNotExist())
                .andExpect(jsonPath(member + "password").doesNotExist())
                .andExpect(jsonPath(member + "authorities").doesNotExist());
    }

    @Then("the community map directory is empty")
    public void emptyDirectory() throws Exception {
        steps.result.andExpect(jsonPath("$.page.totalElements").value(0))
                .andExpect(jsonPath("$._embedded.users").isEmpty());
    }
}
