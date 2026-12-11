package sumdu.edu.ua.travel.service;

import java.math.BigDecimal;
import java.util.List;

/** Підсумкові показники плану: бюджет, тривалість і довжина маршруту. */
public class PlanSummary {

    private final int locationsCount;
    private final long days;
    private final int totalDurationH;
    private final BigDecimal locationsBudget;
    private final BigDecimal remainingBudget;
    private final boolean overBudget;
    private final double distanceKm;
    private final List<RouteLeg> legs;

    public PlanSummary(int locationsCount, long days, int totalDurationH, BigDecimal locationsBudget,
                       BigDecimal remainingBudget, boolean overBudget, double distanceKm, List<RouteLeg> legs) {
        this.locationsCount = locationsCount;
        this.days = days;
        this.totalDurationH = totalDurationH;
        this.locationsBudget = locationsBudget;
        this.remainingBudget = remainingBudget;
        this.overBudget = overBudget;
        this.distanceKm = distanceKm;
        this.legs = legs;
    }

    public int getLocationsCount() { return locationsCount; }
    public long getDays() { return days; }
    public int getTotalDurationH() { return totalDurationH; }
    public BigDecimal getLocationsBudget() { return locationsBudget; }
    public BigDecimal getRemainingBudget() { return remainingBudget; }
    public boolean isOverBudget() { return overBudget; }
    public double getDistanceKm() { return distanceKm; }
    public List<RouteLeg> getLegs() { return legs; }
}
