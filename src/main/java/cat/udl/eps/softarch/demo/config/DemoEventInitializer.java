package cat.udl.eps.softarch.demo.config;

import cat.udl.eps.softarch.demo.domain.Event;
import cat.udl.eps.softarch.demo.domain.Subcategory;
import cat.udl.eps.softarch.demo.domain.User;
import cat.udl.eps.softarch.demo.repository.EventRepository;
import cat.udl.eps.softarch.demo.repository.SubcategoryRepository;
import cat.udl.eps.softarch.demo.repository.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@Profile({"local & !flyio & !postgres & !test", "postgres & !test"})
@ConditionalOnProperty(name = "vibecheck.seed-events", matchIfMissing = true)
public class DemoEventInitializer implements ApplicationRunner {

    private final boolean postgres;
    private final JdbcTemplate jdbc;
    private final EventRepository eventRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final UserRepository userRepository;

    public DemoEventInitializer(
            Environment environment,
            JdbcTemplate jdbc,
            EventRepository eventRepository,
            SubcategoryRepository subcategoryRepository,
            UserRepository userRepository) {
        this.postgres = environment.matchesProfiles("postgres");
        this.jdbc = jdbc;
        this.eventRepository = eventRepository;
        this.subcategoryRepository = subcategoryRepository;
        this.userRepository = userRepository;
    }

    // Keep H2 schema creation outside the transaction that inserts the sample rows.
    @PostConstruct
    void prepareSeedHistory() {
        jdbc.execute("create table if not exists local_seed_history (seed_name varchar(80) primary key)");
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        // Keep the original marker name so existing H2 databases are never reseeded.
        String seed = "local-events-v1";
        if (!claimSeed(seed)) {
            return;
        }
        User demoUser = userRepository.findById("demo")
                .orElseThrow(() -> new IllegalStateException("The demo user was not initialized"));
        seedEvents(demoUser);
    }

    private boolean claimSeed(String seed) {
        String insert = "insert into local_seed_history (seed_name) values (?)";
        if (postgres) {
            // Concurrent starts share one atomic claim. A failed seed rolls it back.
            return jdbc.update(insert + " on conflict (seed_name) do nothing", seed) == 1;
        }
        if (jdbc.queryForObject("select count(*) from local_seed_history where seed_name = ?",
                Integer.class, seed) > 0) {
            return false;
        }
        return jdbc.update(insert, seed) == 1;
    }

    private void seedEvents(User demoUser) {
        Instant start = Instant.now().truncatedTo(ChronoUnit.DAYS);
        List<DemoEvent> demoEvents = List.of(
                new DemoEvent(
                        "Part A Sample: Erasmus Study Meetup",
                        "A study and language exchange meetup for international students at the University of Lleida.",
                        "Universitat de Lleida, Plaça de Víctor Siurana 1, Lleida",
                        "Study", "Meetings", start.plus(30, ChronoUnit.DAYS).plus(16, ChronoUnit.HOURS),
                        20, BigDecimal.ZERO),
                new DemoEvent(
                        "Part A Sample: Erasmus Running Group",
                        "A casual weekend running meetup for international students at Parc de la Mitjana, Lleida.",
                        "Parc de la Mitjana, Lleida",
                        "Sport", "Running", start.plus(37, ChronoUnit.DAYS).plus(9, ChronoUnit.HOURS),
                        16, BigDecimal.ZERO),
                new DemoEvent(
                        "Part A Sample: Weekend Trip to Tarragona",
                        "Join other Erasmus students for a weekend visit to Tarragona; travel from Lleida together.",
                        "Plaça de la Font, Tarragona",
                        "Trip", "Erasmus trip", start.plus(45, ChronoUnit.DAYS).plus(8, ChronoUnit.HOURS),
                        12, BigDecimal.ZERO),
                new DemoEvent(
                        "Part A Sample: International Food Night",
                        "Bring a dish from home and share its story with other students.",
                        "Centre Civic de Balafia, Lleida", "Party", "Cultural events",
                        start.plus(4, ChronoUnit.DAYS).plus(17, ChronoUnit.HOURS), 30, BigDecimal.ZERO),
                new DemoEvent(
                        "Part A Sample: Sunset Hike to La Seu Vella",
                        "Meet by the river for a relaxed walk up to the cathedral viewpoint.",
                        "Pont Vell, Lleida", "Sport", "Hiking",
                        start.plus(7, ChronoUnit.DAYS).plus(15, ChronoUnit.HOURS), 18, BigDecimal.ZERO),
                new DemoEvent(
                        "Part A Sample: Five-a-Side Football",
                        "Join a mixed team for a friendly match. Pitch rental is split between players.",
                        "Campus de Cappont, Lleida", "Sport", "Football",
                        start.plus(9, ChronoUnit.DAYS).plus(16, ChronoUnit.HOURS), 10, new BigDecimal("3.00")),
                new DemoEvent(
                        "Part A Sample: Barcelona Photo Walk",
                        "Travel together by train and explore the Gothic Quarter with a camera or phone.",
                        "Lleida-Pirineus station, Lleida", "Trip", "Sightseeing",
                        start.plus(12, ChronoUnit.DAYS).plus(7, ChronoUnit.HOURS), 15, new BigDecimal("28.00")),
                new DemoEvent(
                        "Part A Sample: Exam Prep Cafe",
                        "Bring one practice question and work through past exam problems in pairs.",
                        "Biblioteca de Cappont, Lleida", "Study", "Exams",
                        start.plus(14, ChronoUnit.DAYS).plus(13, ChronoUnit.HOURS), 12, BigDecimal.ZERO),
                new DemoEvent(
                        "Part A Sample: Erasmus Salsa Night",
                        "Learn the basic steps together before an evening of Latin music.",
                        "Placa de Sant Joan, Lleida", "Party", "Nightlife",
                        start.plus(18, ChronoUnit.DAYS).plus(19, ChronoUnit.HOURS), 26, new BigDecimal("5.00")),
                new DemoEvent(
                        "Part A Sample: Pyrenees Cabin Weekend",
                        "Share a cabin and explore the mountain trails near Vielha. Meet at the bus station.",
                        "Estacio d'autobusos, Lleida", "Trip", "Weekend getaway",
                        start.plus(24, ChronoUnit.DAYS).plus(8, ChronoUnit.HOURS), 8, new BigDecimal("65.00"))
        );

        demoEvents.forEach(demoEvent -> seedEventIfMissing(demoEvent, demoUser));
    }

    private void seedEventIfMissing(DemoEvent demoEvent, User demoUser) {
        boolean alreadyExists = eventRepository
                .findByTitleContainingIgnoreCase(demoEvent.title())
                .stream()
                .anyMatch(event -> event.getTitle().equalsIgnoreCase(demoEvent.title()));
        if (alreadyExists) {
            return;
        }

        Subcategory subcategory = subcategoryRepository
                .findByNameAndCategory_Name(demoEvent.subcategory(), demoEvent.category())
                .orElseThrow(() -> new IllegalStateException(
                        "Missing demo subcategory: " + demoEvent.category() + " / " + demoEvent.subcategory()));

        Event event = new Event();
        event.setTitle(demoEvent.title());
        event.setDescription(demoEvent.description());
        event.setAddress(demoEvent.address());
        event.setDateTime(demoEvent.dateTime());
        event.setCreator(demoUser);
        event.setMaxParticipants(demoEvent.maxParticipants());
        event.setEstimatedCost(demoEvent.estimatedCost());
        event.setSubcategory(subcategory);
        eventRepository.save(event);
    }

    private record DemoEvent(
            String title,
            String description,
            String address,
            String category,
            String subcategory,
            Instant dateTime,
            int maxParticipants,
            BigDecimal estimatedCost) {
    }
}
