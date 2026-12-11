package sumdu.edu.ua.travel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import sumdu.edu.ua.travel.domain.AppUser;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);

    /** Список користувачів для адміністратора разом із кількістю їхніх планів (один запит). */
    @Query("""
            select new sumdu.edu.ua.travel.repository.UserSummary(
                u.id, u.username, u.email, u.role, u.enabled, u.createdAt, count(p.id))
            from AppUser u left join TravelPlan p on p.owner = u
            group by u.id, u.username, u.email, u.role, u.enabled, u.createdAt
            order by u.createdAt
            """)
    List<UserSummary> findAllWithPlanCount();
}
