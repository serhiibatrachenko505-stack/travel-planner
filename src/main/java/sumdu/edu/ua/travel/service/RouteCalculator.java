package sumdu.edu.ua.travel.service;

import sumdu.edu.ua.travel.domain.Location;
import sumdu.edu.ua.travel.domain.TravelPlan;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Розрахунок показників маршруту: відстані між локаціями, бюджет, тривалість. */
public final class RouteCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private RouteCalculator() {
    }

    /** Відстань по поверхні Землі між двома точками (формула гаверсинусів), км. */
    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * EARTH_RADIUS_KM * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    /** Підсумок плану для локацій, упорядкованих за visit_order. */
    public static PlanSummary summarize(TravelPlan plan, List<Location> orderedLocations) {
        BigDecimal locationsBudget = BigDecimal.ZERO;
        int totalDuration = 0;
        for (Location l : orderedLocations) {
            if (l.getBudget() != null) {
                locationsBudget = locationsBudget.add(l.getBudget());
            }
            if (l.getDurationH() != null) {
                totalDuration += l.getDurationH();
            }
        }

        List<RouteLeg> legs = new ArrayList<>();
        double total = 0;
        Location previous = null;
        for (Location current : orderedLocations) {
            if (!current.hasCoordinates()) {
                continue;            // локації без координат у розрахунку відстані не беруть участі
            }
            if (previous != null) {
                double km = distanceKm(previous.getLatitude().doubleValue(), previous.getLongitude().doubleValue(),
                        current.getLatitude().doubleValue(), current.getLongitude().doubleValue());
                legs.add(new RouteLeg(previous.getName(), current.getName(), km));
                total += km;
            }
            previous = current;
        }

        BigDecimal planBudget = plan.getBudget() == null ? BigDecimal.ZERO : plan.getBudget();
        BigDecimal remaining = planBudget.subtract(locationsBudget);
        long days = ChronoUnit.DAYS.between(plan.getStartDate(), plan.getEndDate()) + 1;

        return new PlanSummary(orderedLocations.size(), days, totalDuration, locationsBudget,
                remaining, remaining.signum() < 0, total, legs);
    }
}
