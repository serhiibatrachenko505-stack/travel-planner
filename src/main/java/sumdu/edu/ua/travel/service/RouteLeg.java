package sumdu.edu.ua.travel.service;

/** Відрізок маршруту між двома послідовними локаціями. */
public class RouteLeg {

    private final String from;
    private final String to;
    private final double distanceKm;

    public RouteLeg(String from, String to, double distanceKm) {
        this.from = from;
        this.to = to;
        this.distanceKm = distanceKm;
    }

    public String getFrom() { return from; }
    public String getTo() { return to; }
    public double getDistanceKm() { return distanceKm; }
}
