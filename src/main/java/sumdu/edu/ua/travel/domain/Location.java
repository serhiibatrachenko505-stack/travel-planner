package sumdu.edu.ua.travel.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/** Локація маршруту (таблиця locations). */
@Entity
@Table(name = "locations")
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "travel_plan_id", nullable = false)
    private TravelPlan travelPlan;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "text")
    private String address;

    @Column(precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(precision = 9, scale = 6)
    private BigDecimal longitude;

    @Column(name = "visit_order", nullable = false)
    private Integer visitOrder;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal budget = BigDecimal.ZERO;

    @Column(name = "departure_date")
    private LocalDateTime departureDate;

    @Column(name = "duration_h")
    private Integer durationH;

    @Column(columnDefinition = "text")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Location() {
    }

    public Location(TravelPlan travelPlan) {
        this.travelPlan = travelPlan;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public boolean hasCoordinates() {
        return latitude != null && longitude != null;
    }

    public UUID getId() { return id; }
    public TravelPlan getTravelPlan() { return travelPlan; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public BigDecimal getLatitude() { return latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public Integer getVisitOrder() { return visitOrder; }
    public BigDecimal getBudget() { return budget; }
    public LocalDateTime getDepartureDate() { return departureDate; }
    public Integer getDurationH() { return durationH; }
    public String getNotes() { return notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public void setVisitOrder(Integer visitOrder) { this.visitOrder = visitOrder; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    public void setDepartureDate(LocalDateTime departureDate) { this.departureDate = departureDate; }
    public void setDurationH(Integer durationH) { this.durationH = durationH; }
    public void setNotes(String notes) { this.notes = notes; }
}
