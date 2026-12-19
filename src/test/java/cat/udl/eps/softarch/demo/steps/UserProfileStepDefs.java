package cat.udl.eps.softarch.demo.steps;

import cat.udl.eps.softarch.demo.repository.UserRepository;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class UserProfileStepDefs {
    private final StepDefs stepDefs;
    private final UserRepository userRepository;

    public UserProfileStepDefs(StepDefs stepDefs, UserRepository userRepository) {
        this.stepDefs = stepDefs;
        this.userRepository = userRepository;
    }

    @When("I register a student with a home city:")
    public void registerWithOrigin(String json) throws Exception {
        stepDefs.result = stepDefs.mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON).content(json).accept(MediaType.APPLICATION_JSON));
    }

    @When("I view the profile of {string}")
    public void iViewTheProfileOf(String username) throws Exception {
        stepDefs.result = stepDefs.mockMvc.perform(
                get("/users/{username}", username)
                    .accept(MediaType.APPLICATION_JSON)
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print());
    }

    @When("I update my profile with:")
    public void iUpdateMyProfileWith(DataTable table) throws Exception {
        updateProfile(AuthenticationStepDefs.currentUsername, table);
    }

    @When("I update my profile with the JSON body:")
    public void iUpdateMyProfileWithTheJsonBody(String json) throws Exception {
        stepDefs.result = stepDefs.mockMvc.perform(
                patch("/users/{username}", AuthenticationStepDefs.currentUsername)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json)
                    .characterEncoding(StandardCharsets.UTF_8)
                    .accept(MediaType.APPLICATION_JSON)
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print());
    }

    @When("I update the profile of {string} with:")
    public void iUpdateTheProfileOfWith(String username, DataTable table) throws Exception {
        updateProfile(username, table);
    }

    @Then("the profile shows home city {string} in country {string}")
    public void profileShowsOrigin(String city, String country) throws Exception {
        stepDefs.result.andExpect(jsonPath("$.homeCity", is(city)))
                .andExpect(jsonPath("$.originCountry", is(country)));
    }

    @Then("the profile has username {string}")
    public void theProfileHasUsername(String username) throws Exception {
        stepDefs.result.andExpect(jsonPath("$.username", is(username)));
    }

    @And("the profile has email {string}")
    public void theProfileHasEmail(String email) throws Exception {
        stepDefs.result.andExpect(jsonPath("$.email", is(email)));
    }

    @And("the profile has full name {string}")
    public void theProfileHasFullName(String fullName) throws Exception {
        stepDefs.result.andExpect(jsonPath("$.fullName", is(fullName)));
    }

    @And("the profile does not expose the password")
    public void theProfileDoesNotExposeThePassword() throws Exception {
        stepDefs.result.andExpect(jsonPath("$.password").doesNotExist());
    }

    @When("I list the users")
    public void iListTheUsers() throws Exception {
        stepDefs.result = stepDefs.mockMvc.perform(
                get("/users")
                    .accept(MediaType.APPLICATION_JSON)
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print());
    }

    @When("I delete the user {string}")
    public void iDeleteTheUser(String username) throws Exception {
        stepDefs.result = stepDefs.mockMvc.perform(
                delete("/users/{username}", username)
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print());
    }

    @And("the profile does not contain the field {string}")
    public void theProfileDoesNotContainTheField(String field) throws Exception {
        stepDefs.result.andExpect(jsonPath("$." + field).doesNotExist());
    }

    @And("the profile has the field {string}")
    public void theProfileHasTheField(String field) throws Exception {
        stepDefs.result.andExpect(jsonPath("$." + field).exists());
    }

    // Test accounts are registered with the email "<username>@sample.app"
    @And("the user {string} is in the list without an email")
    public void theUserIsInTheListWithoutAnEmail(String username) throws Exception {
        stepDefs.result
            .andExpect(jsonPath("$._embedded.users[*].username").value(hasItem(username)))
            .andExpect(jsonPath("$._embedded.users[*].email").value(not(hasItem(username + "@sample.app"))));
    }

    @And("the user {string} no longer exists")
    public void theUserNoLongerExists(String username) {
        assertThat(userRepository.existsById(username), is(false));
    }

    @And("the user {string} still exists")
    public void theUserStillExists(String username) {
        assertThat(userRepository.existsById(username), is(true));
    }

    private void updateProfile(String username, DataTable table) throws Exception {
        // PATCH so that fields missing from the table keep their stored values
        stepDefs.result = stepDefs.mockMvc.perform(
                patch("/users/{username}", username)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(stepDefs.mapper.writeValueAsString(table.asMap(String.class, String.class)))
                    .characterEncoding(StandardCharsets.UTF_8)
                    .accept(MediaType.APPLICATION_JSON)
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print());
    }
}
