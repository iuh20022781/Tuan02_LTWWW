package fit.se.cdi;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class UserService {
    public List<User> findAll() {
        return List.of(
                new User(1L, "Mai", "Bui", "mai.bui@example.com"),
                new User(2L, "An", "Nguyen", "an.nguyen@example.com"),
                new User(3L, "Linh", "Tran", "linh.tran@example.com")
        );
    }

    public User findById(long id) {
        return findAll().stream().filter(u -> u.getId() == id).findFirst().orElse(null);
    }
}
