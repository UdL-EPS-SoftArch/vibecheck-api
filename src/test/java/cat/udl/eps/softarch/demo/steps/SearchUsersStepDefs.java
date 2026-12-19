package cat.udl.eps.softarch.demo.steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class SearchUsersStepDefs {
    private static final String SEARCH = "/users/search/findByIdContainingIgnoreCase";

    private final StepDefs stepDefs;

    public SearchUsersStepDefs(StepDefs stepDefs) {
        this.stepDefs = stepDefs;
    }

    @When("I search users by {string}")
    public void iSearchUsersBy(String text) throws Exception {
        search(get(SEARCH).param("text", text));
    }

    @When("^I search users by \"([^\"]*)\" that are (suspended|active)$")
    public void iSearchUsersByStatus(String text, String state) throws Exception {
        search(get(SEARCH + "AndSuspended").param("text", text)
                .param("suspended", String.valueOf(state.equals("suspended"))));
    }

    @When("I search users by {string} in pages of {int}")
    public void iSearchUsersInPagesOf(String text, int size) throws Exception {
        search(get(SEARCH).param("text", text).param("size", String.valueOf(size)));
    }

    @Then("the users found are {string}")
    public void theUsersFoundAre(String usernames) throws Exception {
        List<String> found = new ArrayList<>();
        for (JsonNode user : body().path("_embedded").path("users")) {
            found.add(user.path("username").asString());
        }
        assertEquals(usernames, String.join(",", found));
    }

    @And("the search has {int} pages")
    public void theSearchHasPages(int pages) throws Exception {
        assertEquals(pages, body().path("page").path("totalPages").asInt());
    }

    private void search(MockHttpServletRequestBuilder request) throws Exception {
        stepDefs.result = stepDefs.mockMvc.perform(request
                    .param("sort", "id")
                    .accept(MediaType.APPLICATION_JSON)
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print());
    }

    private JsonNode body() throws Exception {
        return stepDefs.mapper.readTree(stepDefs.result.andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }
}
