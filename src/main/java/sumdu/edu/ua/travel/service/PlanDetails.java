package sumdu.edu.ua.travel.service;

import sumdu.edu.ua.travel.domain.Location;
import sumdu.edu.ua.travel.domain.TravelPlan;

import java.util.List;

/** Усе, що потрібно сторінці перегляду плану. */
public class PlanDetails {

    private final TravelPlan plan;
    private final List<Location> locations;
    private final PlanSummary summary;
    private final boolean canEdit;
    private final boolean owner;

    public PlanDetails(TravelPlan plan, List<Location> locations, PlanSummary summary, boolean canEdit, boolean owner) {
        this.plan = plan;
        this.locations = locations;
        this.summary = summary;
        this.canEdit = canEdit;
        this.owner = owner;
    }

    public TravelPlan getPlan() { return plan; }
    public List<Location> getLocations() { return locations; }
    public PlanSummary getSummary() { return summary; }
    public boolean isCanEdit() { return canEdit; }
    public boolean isOwner() { return owner; }
}
