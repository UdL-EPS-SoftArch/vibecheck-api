package cat.udl.eps.softarch.demo.config;

import cat.udl.eps.softarch.demo.domain.User;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelProcessor;
import org.springframework.hateoas.server.core.Relation;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Hides private account fields (email, admin, suspended, authorities) from users who are neither
 * the account owner nor an admin. Spring Data REST serializes the User entity as it is, so the
 * content of those responses is replaced by the public fields and the HAL links are kept.
 */
@Component
public class UserVisibilityProcessor implements RepresentationModelProcessor<EntityModel<User>> {

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public EntityModel<User> process(EntityModel<User> model) {
        User user = model.getContent();
        if (user == null || canSeePrivateFields(user.getUsername())) {
            return model;
        }
        EntityModel publicView = EntityModel.of(new PublicUser(user.getUsername(), user.getFullName()));
        return (EntityModel<User>) publicView.add(model.getLinks());
    }

    private static boolean canSeePrivateFields(String username) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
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
}
