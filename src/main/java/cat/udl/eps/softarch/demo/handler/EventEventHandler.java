package cat.udl.eps.softarch.demo.handler;

import cat.udl.eps.softarch.demo.domain.Event;
import cat.udl.eps.softarch.demo.domain.User;
import cat.udl.eps.softarch.demo.repository.EventRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.data.rest.core.annotation.*;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Component
@RepositoryEventHandler
public class EventEventHandler {

    private final EntityManagerFactory entityManagerFactory;

    private final EventRepository eventRepository;

    public EventEventHandler(EntityManagerFactory entityManagerFactory, EventRepository eventRepository) {
        this.entityManagerFactory = entityManagerFactory;
        this.eventRepository = eventRepository;
    }

    @HandleBeforeCreate
    public void handleEventPreCreate(Event event) {
        User owner = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        event.setCreator(owner);
        ensureFuture(event.getDateTime());
    }

    @HandleBeforeSave
    public void handleEventPreSave(Event event) {
        String storedCreator = persistedCreatorId(event.getId());
        if (storedCreator == null) {
            throw new ResourceNotFoundException("Event not found");
        }
        ensureOwner(storedCreator);
        if (event.getCreator() == null) {
            event.setCreator(persistedCreator(storedCreator));
        } else if (!storedCreator.equals(event.getCreator().getUsername())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The creator of an event cannot be changed");
        }
        Instant newDateTime = event.getDateTime();
        if (newDateTime != null && !newDateTime.equals(persistedDateTime(event.getId()))) {
            ensureFuture(newDateTime);
        }
    }

    @HandleBeforeDelete
    public void handleEventPreDelete(Event event) {
        ensureOwner(event.getCreator().getUsername());
    }

    @HandleBeforeLinkSave
    public void handleEventPreLinkSave(Event event, Object linked) {
        if (!(linked instanceof Set<?>)) {
            ensureOwner(persistedCreatorId(event.getId()));
            return;
        }
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        eventRepository.findByIdForUpdate(event.getId());
        Set<String> before = persistedParticipants(event.getId());
        Set<String> after = usernames(event.getParticipants());

        Set<String> changed = new HashSet<>(after);
        changed.addAll(before);
        changed.removeIf(name -> before.contains(name) == after.contains(name));
        if (!changed.stream().allMatch(username::equals)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only join or leave an event yourself");
        }
        Set<String> joined = new HashSet<>(after);
        joined.removeAll(before);
        if (!joined.isEmpty() && before.size() + joined.size() > event.getMaxParticipants()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Event is full");
        }
    }

    @HandleBeforeLinkDelete
    public void handleEventPreLinkDelete(Event event, Object linked) {
        if (linked instanceof Set<?>) {
            // The event does not say which participant is removed, so it is read from /events/{id}/participants/{username}
            String removed = removedParticipant();
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            if (removed != null && !removed.equals(username)) {
                throw new AccessDeniedException("You can only leave an event yourself");
            }
            return;
        }
        ensureOwner(persistedCreatorId(event.getId()));
    }

    private String removedParticipant() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return null;
        }
        String path = attributes.getRequest().getRequestURI();
        int marker = path.indexOf("/participants/");
        return marker < 0 ? null : URLDecoder.decode(path.substring(marker + "/participants/".length()), StandardCharsets.UTF_8);
    }

    private void ensureFuture(Instant dateTime) {
        if (dateTime != null && !dateTime.isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event date must be in the future");
        }
    }

    private Instant persistedDateTime(Long eventId) {
        try (EntityManager entityManager = entityManagerFactory.createEntityManager()) {
            return entityManager.createQuery(
                    "SELECT e.dateTime FROM Event e WHERE e.id = :id", Instant.class)
                    .setParameter("id", eventId)
                    .getResultStream().findFirst().orElse(null);
        }
    }

    private Set<String> persistedParticipants(Long eventId) {
        // A fresh persistence context: the request-scoped one already holds the modified collection
        try (EntityManager entityManager = entityManagerFactory.createEntityManager()) {
            return new HashSet<>(entityManager.createQuery(
                    "SELECT p.id FROM Event e JOIN e.participants p WHERE e.id = :id", String.class)
                    .setParameter("id", eventId)
                    .getResultList());
        }
    }

    private Set<String> usernames(Set<User> users) {
        Set<String> names = new HashSet<>();
        users.forEach(user -> names.add(user.getUsername()));
        return names;
    }

    private String persistedCreatorId(Long eventId) {
        try (EntityManager entityManager = entityManagerFactory.createEntityManager()) {
            return entityManager.createQuery(
                    "SELECT e.creator.id FROM Event e WHERE e.id = :id", String.class)
                    .setParameter("id", eventId)
                    .getResultStream().findFirst().orElse(null);
        }
    }

    private User persistedCreator(String username) {
        try (EntityManager entityManager = entityManagerFactory.createEntityManager()) {
            return entityManager.find(User.class, username);
        }
    }

    private void ensureOwner(String creatorUsername) {
        User owner = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!owner.isAdmin() && !owner.getUsername().equals(creatorUsername)) {
            throw new AccessDeniedException("Only the event creator can modify or delete this event");
        }
    }
}
