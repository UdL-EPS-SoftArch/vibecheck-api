package cat.udl.eps.softarch.demo.config;

import cat.udl.eps.softarch.demo.domain.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelProcessor;
import org.springframework.hateoas.server.core.Relation;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Hides private account fields (email, admin, suspended, authorities) from users who are neither
 * the account owner nor an admin. Spring Data REST serializes the User entity as it is, so the
 * content of those responses is replaced by the public fields and the HAL links are kept.
 */
@Component
public class UserVisibilityProcessor implements RepresentationModelProcessor<EntityModel<User>> {
    private final HttpServletRequest request;

    public UserVisibilityProcessor(HttpServletRequest request) {
        this.request = request;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public EntityModel<User> process(EntityModel<User> model) {
        User user = model.getContent();
        Authentication viewer = SecurityContextHolder.getContext().getAuthentication();
        boolean signedIn = viewer != null && viewer.isAuthenticated() && !(viewer instanceof AnonymousAuthenticationToken);
        // Even the caller's own directory entry must use the limited representation.
        boolean directory = request.getRequestURI().equals(request.getContextPath() + "/users/search/community");
        if (user == null || (!directory && signedIn && canSeePrivateFields(viewer, user.getUsername()))) {
            return model;
        }
        boolean share = signedIn && Boolean.TRUE.equals(user.getShowOnCommunityMap()) && !user.isSuspended();
        EntityModel publicView = share
                ? EntityModel.of(new CommunityUser(user.getUsername(), user.getFullName(),
                        user.getOriginCountry(), user.getHomeCity()))
                : EntityModel.of(new PublicUser(user.getUsername(), user.getFullName()));
        return (EntityModel<User>) publicView.add(model.getLinks());
    }

    private static boolean canSeePrivateFields(Authentication authentication, String username) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        return admin || authentication.getName().equals(username);
    }

    /**
     * The fields any logged-in user may see about another account. The relation names keep the
     * collection under "users" and the items under "user", as for the full User representation.
     */
    @Relation(value = "user", collectionRelation = "users")
    public record PublicUser(String username, String fullName) {
    }

    @Relation(value = "user", collectionRelation = "users")
    public record CommunityUser(String username, String fullName, String originCountry, String homeCity) {
    }
}
