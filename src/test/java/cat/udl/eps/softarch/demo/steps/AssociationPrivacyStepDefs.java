package cat.udl.eps.softarch.demo.steps;

import cat.udl.eps.softarch.demo.domain.Comment;
import cat.udl.eps.softarch.demo.domain.Event;
import cat.udl.eps.softarch.demo.repository.CommentRepository;
import cat.udl.eps.softarch.demo.repository.EventRepository;
import cat.udl.eps.softarch.demo.repository.SubcategoryRepository;
import cat.udl.eps.softarch.demo.repository.UserRepository;
import io.cucumber.java.en.And;
import io.cucumber.java.en.When;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.StreamSupport;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class AssociationPrivacyStepDefs {
    private static final MediaType URI_LIST = MediaType.parseMediaType("text/uri-list");

    private final StepDefs stepDefs;
    private final EventRepository eventRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final SubcategoryRepository subcategoryRepository;

    public AssociationPrivacyStepDefs(StepDefs stepDefs, EventRepository eventRepository,
                                      CommentRepository commentRepository, UserRepository userRepository,
                                      SubcategoryRepository subcategoryRepository) {
        this.stepDefs = stepDefs;
        this.eventRepository = eventRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.subcategoryRepository = subcategoryRepository;
    }

    @When("I get the creator of the event titled {string}")
    public void iGetTheCreatorOfTheEvent(String title) throws Exception {
        stepDefs.result = stepDefs.mockMvc.perform(
                get(eventUri(title) + "/creator")
                    .accept(MediaType.APPLICATION_JSON)
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print());
    }

    @When("I get the author of the comment with content {string}")
    public void iGetTheAuthorOfTheComment(String content) throws Exception {
        stepDefs.result = stepDefs.mockMvc.perform(
                get(comment(content).getUri() + "/author")
                    .accept(MediaType.APPLICATION_JSON)
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print());
    }

    @When("I search the events attended by {string}")
    public void iSearchTheEventsAttendedBy(String username) throws Exception {
        stepDefs.result = stepDefs.mockMvc.perform(
                get("/events/search/findByParticipants_Username").param("username", username)
                    .accept(MediaType.APPLICATION_JSON)
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print());
    }

    @When("I change the creator of the event titled {string} to {string}")
    public void iChangeTheCreatorOfTheEvent(String title, String username) throws Exception {
        stepDefs.result = stepDefs.mockMvc.perform(
                put(eventUri(title) + "/creator")
                    .contentType(URI_LIST)
                    .content(userUri(username))
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print());
    }

    @When("I change the author of the comment with content {string} to {string}")
    public void iChangeTheAuthorOfTheComment(String content, String username) throws Exception {
        stepDefs.result = stepDefs.mockMvc.perform(
                put(comment(content).getUri() + "/author")
                    .contentType(URI_LIST)
                    .content(userUri(username))
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print());
    }

    @When("I edit the author of the comment with content {string} to {string}")
    public void iEditTheAuthorOfTheComment(String content, String username) throws Exception {
        stepDefs.result = stepDefs.mockMvc.perform(
                patch(comment(content).getUri())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(stepDefs.mapper.writeValueAsString(Map.of("author", userUri(username))))
                    .characterEncoding(StandardCharsets.UTF_8)
                    .accept(MediaType.APPLICATION_JSON)
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print());
    }

    @When("I change the subcategory of the event titled {string} to {string}")
    public void iChangeTheSubcategoryOfTheEvent(String title, String subcategoryName) throws Exception {
        String subcategoryUri = subcategoryRepository.findByName(subcategoryName).get(0).getUri();
        stepDefs.result = stepDefs.mockMvc.perform(
                put(eventUri(title) + "/subcategory")
                    .contentType(URI_LIST)
                    .content(subcategoryUri)
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print());
    }

    @When("I change the event of the comment with content {string} to the event titled {string}")
    public void iChangeTheEventOfTheComment(String content, String title) throws Exception {
        stepDefs.result = stepDefs.mockMvc.perform(
                put(comment(content).getUri() + "/event")
                    .contentType(URI_LIST)
                    .content(eventUri(title))
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print());
    }

    @And("the comment author stays {string}")
    public void theCommentAuthorStays(String username) throws Exception {
        stepDefs.result = stepDefs.mockMvc.perform(
                get(comment("Original comment").getUri() + "/author")
                    .accept(MediaType.APPLICATION_JSON)
                    .with(AuthenticationStepDefs.authenticate()))
            .andDo(print())
            .andExpect(jsonPath("$.username", is(username)));
    }

    private String eventUri(String title) {
        return StreamSupport.stream(eventRepository.findAll().spliterator(), false)
                .filter(event -> title.equals(event.getTitle()))
                .map(Event::getUri)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No event titled \"" + title + "\""));
    }

    private Comment comment(String content) {
        return StreamSupport.stream(commentRepository.findAll().spliterator(), false)
                .filter(candidate -> content.equals(candidate.getContent()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No comment with content \"" + content + "\""));
    }

    private String userUri(String username) {
        return userRepository.findById(username).orElseThrow().getUri();
    }
}
