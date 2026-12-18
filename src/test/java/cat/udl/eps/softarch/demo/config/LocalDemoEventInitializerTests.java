package cat.udl.eps.softarch.demo.config;

import cat.udl.eps.softarch.demo.domain.Event;
import cat.udl.eps.softarch.demo.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("local")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:local-demo-seed-test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class LocalDemoEventInitializerTests {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private LocalDemoEventInitializer initializer;

    @Test
    void seedsMissingEventsOnceAndPreservesExistingChanges() throws Exception {
        List<Event> seededEvents = sampleEvents();
        assertThat(seededEvents).hasSize(10);

        Event updatedEvent = findSampleEvent("Part A Sample: Erasmus Study Meetup");
        updatedEvent.setDescription("Locally edited description");
        eventRepository.save(updatedEvent);

        initializer.run(new DefaultApplicationArguments(new String[0]));

        assertThat(sampleEvents()).hasSize(10);
        assertThat(findSampleEvent("Part A Sample: Erasmus Study Meetup").getDescription())
                .isEqualTo("Locally edited description");
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void keepsRenamesAndDeletionsAcrossRestarts() {
        Event renamed = findSampleEvent("Part A Sample: Erasmus Running Group");
        renamed.setTitle("Morning run");
        eventRepository.save(renamed);
        eventRepository.delete(findSampleEvent("Part A Sample: Weekend Trip to Tarragona"));
        initializer.run(new DefaultApplicationArguments());
        assertThat(eventRepository.count()).isEqualTo(9);
        assertThat(eventRepository.findByTitleContainingIgnoreCase("Morning run")).hasSize(1);
    }

    @Test
    void viewerQueriesMatchTheirColumns(@Autowired jakarta.persistence.EntityManager database) {
        for (var view : LocalDatabaseViewer.VIEWS) {
            var query = database.createQuery(view.query(), Object[].class);
            var rows = query.getResultList();
            assertThat(rows).allSatisfy(row -> assertThat(row).hasSize(view.columns().split(",").length));
            assertThat(view.query()).doesNotContainIgnoringCase("password");
            if (view.name().equals("Events")) {
                assertThat(rows).hasSize(10);
                assertThat(rows).extracting(row -> row[3]).contains("Party", "Study", "Trip", "Sport");
            }
        }
    }

    private List<Event> sampleEvents() {
        return eventRepository.findByTitleContainingIgnoreCase("Part A Sample:")
                .stream()
                .filter(event -> event.getTitle().startsWith("Part A Sample:"))
                .toList();
    }

    private Event findSampleEvent(String title) {
        return sampleEvents().stream()
                .filter(event -> event.getTitle().equals(title))
                .findFirst()
                .orElseThrow();
    }
}
