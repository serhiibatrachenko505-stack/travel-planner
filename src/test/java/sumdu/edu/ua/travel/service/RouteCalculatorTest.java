package sumdu.edu.ua.travel.service;

import org.junit.jupiter.api.Test;
import sumdu.edu.ua.travel.domain.AppUser;
import sumdu.edu.ua.travel.domain.Location;
import sumdu.edu.ua.travel.domain.Role;
import sumdu.edu.ua.travel.domain.TravelPlan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RouteCalculatorTest {

    @Test
    void distanceBetweenKyivAndLvivIsAbout470Km() {
        double km = RouteCalculator.distanceKm(50.4501, 30.5234, 49.8397, 24.0297);
        assertEquals(469, km, 10);
    }

    @Test
    void summaryCountsBudgetDurationAndDetectsOverBudget() {
        TravelPlan plan = plan(new BigDecimal("1000.00"));
        Location a = location(plan, "A", "600.00", 50.0, 30.0, 3);
        Location b = location(plan, "B", "500.00", 50.0, 31.0, 2);

        PlanSummary s = RouteCalculator.summarize(plan, List.of(a, b));

        assertEquals(2, s.getLocationsCount());
        assertEquals(3, s.getDays());
        assertEquals(5, s.getTotalDurationH());
        assertEquals(new BigDecimal("1100.00"), s.getLocationsBudget());
        assertEquals(new BigDecimal("-100.00"), s.getRemainingBudget());
        assertTrue(s.isOverBudget());
        assertEquals(1, s.getLegs().size());
        assertTrue(s.getDistanceKm() > 60 && s.getDistanceKm() < 80);
    }

    @Test
    void locationsWithoutCoordinatesAreSkippedInDistance() {
        TravelPlan plan = plan(new BigDecimal("5000.00"));
        Location a = location(plan, "A", "100.00", 50.0, 30.0, null);
        Location noCoords = location(plan, "Без координат", "100.00", null, null, null);
        Location c = location(plan, "C", "100.00", 50.0, 30.5, null);

        PlanSummary s = RouteCalculator.summarize(plan, List.of(a, noCoords, c));

        assertEquals(1, s.getLegs().size());
        assertEquals("A", s.getLegs().get(0).getFrom());
        assertEquals("C", s.getLegs().get(0).getTo());
        assertFalse(s.isOverBudget());
    }

    static TravelPlan plan(BigDecimal budget) {
        TravelPlan plan = new TravelPlan(new AppUser("u", "u@test", "x", Role.USER));
        plan.setTitle("Test");
        plan.setStartDate(LocalDate.of(2027, 6, 1));
        plan.setEndDate(LocalDate.of(2027, 6, 3));
        plan.setBudget(budget);
        plan.setCurrency("UAH");
        return plan;
    }

    static Location location(TravelPlan plan, String name, String budget, Double lat, Double lon, Integer hours) {
        Location l = new Location(plan);
        l.setName(name);
        l.setBudget(new BigDecimal(budget));
        l.setLatitude(lat == null ? null : BigDecimal.valueOf(lat));
        l.setLongitude(lon == null ? null : BigDecimal.valueOf(lon));
        l.setDurationH(hours);
        return l;
    }
}
