package sumdu.edu.ua.travel.actuator;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;
import sumdu.edu.ua.travel.repository.LocationRepository;
import sumdu.edu.ua.travel.repository.TravelPlanRepository;
import sumdu.edu.ua.travel.repository.UserRepository;

import java.util.Map;

/** Додає до /actuator/info статистику предметної області. */
@Component
public class TravelInfoContributor implements InfoContributor {

    private final TravelPlanRepository plans;
    private final LocationRepository locations;
    private final UserRepository users;

    public TravelInfoContributor(TravelPlanRepository plans, LocationRepository locations, UserRepository users) {
        this.plans = plans;
        this.locations = locations;
        this.users = users;
    }

    @Override
    public void contribute(Info.Builder builder) {
        builder.withDetail("travelStats", Map.of(
                "users", users.count(),
                "plans", plans.count(),
                "publicPlans", plans.countByPublicPlanTrue(),
                "locations", locations.count()));
    }
}
