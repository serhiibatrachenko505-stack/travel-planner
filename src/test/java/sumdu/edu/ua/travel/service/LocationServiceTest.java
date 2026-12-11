package sumdu.edu.ua.travel.service;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import sumdu.edu.ua.travel.domain.Location;
import sumdu.edu.ua.travel.domain.TravelPlan;
import sumdu.edu.ua.travel.repository.LocationRepository;
import sumdu.edu.ua.travel.service.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LocationServiceTest {

    private LocationRepository locations;
    private TravelPlanService planService;
    private LocationService service;

    private final UUID planId = UUID.randomUUID();
    private final Actor actor = new Actor(UUID.randomUUID(), "owner", false);
    private TravelPlan plan;

    @BeforeEach
    void setUp() {
        locations = mock(LocationRepository.class);
        planService = mock(TravelPlanService.class);
        service = new LocationService(locations, planService, new SimpleMeterRegistry());
        plan = RouteCalculatorTest.plan(new BigDecimal("1000"));     // подорож 01.06.2027 – 03.06.2027
        when(planService.loadPlanForEdit(planId, actor)).thenReturn(plan);
    }

    private static LocationCommand command(LocalDateTime departure, BigDecimal lat, BigDecimal lon) {
        return new LocationCommand("Музей", null, lat, lon, new BigDecimal("100"), departure, 2, null);
    }

    @Test
    void newLocationIsAddedToTheEndOfRoute() {
        when(locations.findMaxVisitOrder(planId)).thenReturn(3);
        when(locations.save(any(Location.class))).thenAnswer(inv -> inv.getArgument(0));

        Location saved = service.add(planId, command(LocalDateTime.of(2027, 6, 2, 10, 0), null, null), actor);

        assertEquals(4, saved.getVisitOrder());
        assertEquals("Музей", saved.getName());
    }

    @Test
    void departureOutsideTripDatesIsRejected() {
        BusinessRuleException e = assertThrows(BusinessRuleException.class,
                () -> service.add(planId, command(LocalDateTime.of(2027, 6, 10, 10, 0), null, null), actor));
        assertEquals("departureDate", e.getField());
        verify(locations, never()).save(any());
    }

    @Test
    void lastDayOfTripIsAllowed() {
        when(locations.save(any(Location.class))).thenAnswer(inv -> inv.getArgument(0));
        Location saved = service.add(planId, command(LocalDateTime.of(2027, 6, 3, 23, 0), null, null), actor);
        assertEquals(1, saved.getVisitOrder());
    }

    @Test
    void onlyOneCoordinateIsRejected() {
        assertThrows(BusinessRuleException.class,
                () -> service.add(planId, command(null, new BigDecimal("50.1"), null), actor));
    }

    @Test
    void moveUpSwapsNeighboursAndKeepsSequence() {
        Location a = located("A", 1);
        Location b = located("B", 2);
        Location c = located("C", 3);
        when(locations.findByTravelPlanIdOrderByVisitOrderAsc(planId)).thenReturn(List.of(a, b, c));

        service.move(planId, c.getId(), LocationService.Direction.UP, actor);

        assertEquals(1, a.getVisitOrder());
        assertEquals(2, c.getVisitOrder());
        assertEquals(3, b.getVisitOrder());
    }

    @Test
    void firstLocationCannotMoveUp() {
        Location a = located("A", 1);
        Location b = located("B", 2);
        when(locations.findByTravelPlanIdOrderByVisitOrderAsc(planId)).thenReturn(List.of(a, b));

        assertThrows(BusinessRuleException.class,
                () -> service.move(planId, a.getId(), LocationService.Direction.UP, actor));
    }

    private Location located(String name, int order) {
        Location l = new Location(plan);
        ReflectionTestUtils.setField(l, "id", UUID.randomUUID());
        l.setName(name);
        l.setVisitOrder(order);
        return l;
    }
}
