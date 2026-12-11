package sumdu.edu.ua.travel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sumdu.edu.ua.travel.domain.Location;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LocationRepository extends JpaRepository<Location, UUID> {

    List<Location> findByTravelPlanIdOrderByVisitOrderAsc(UUID travelPlanId);

    Optional<Location> findByIdAndTravelPlanId(UUID id, UUID travelPlanId);

    @Query("select coalesce(max(l.visitOrder), 0) from Location l where l.travelPlan.id = :planId")
    int findMaxVisitOrder(@Param("planId") UUID planId);
}
