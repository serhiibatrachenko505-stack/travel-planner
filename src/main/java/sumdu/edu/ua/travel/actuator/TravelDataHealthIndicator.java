package sumdu.edu.ua.travel.actuator;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import sumdu.edu.ua.travel.repository.TravelPlanRepository;
import sumdu.edu.ua.travel.repository.UserRepository;

/**
 * Власний індикатор стану: перевіряє, що дані предметної області доступні
 * і в системі є хоча б один адміністратор. Відображається в /actuator/health як "travelData".
 */
@Component("travelData")
public class TravelDataHealthIndicator implements HealthIndicator {

    private final TravelPlanRepository plans;
    private final UserRepository users;

    public TravelDataHealthIndicator(TravelPlanRepository plans, UserRepository users) {
        this.plans = plans;
        this.users = users;
    }

    @Override
    public Health health() {
        try {
            long planCount = plans.count();
            long userCount = users.count();
            boolean hasAdmin = users.findAll().stream().anyMatch(u -> u.isAdmin() && u.isEnabled());
            Health.Builder builder = hasAdmin ? Health.up() : Health.down();
            return builder
                    .withDetail("plans", planCount)
                    .withDetail("users", userCount)
                    .withDetail("activeAdmin", hasAdmin)
                    .build();
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }
}
