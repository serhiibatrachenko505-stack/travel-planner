package sumdu.edu.ua.travel.web.form;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import sumdu.edu.ua.travel.domain.Location;
import sumdu.edu.ua.travel.service.LocationCommand;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Форма додавання / редагування локації маршруту. */
public class LocationForm {

    @NotBlank(message = "Вкажіть назву локації")
    @Size(max = 200, message = "Назва не довша за 200 символів")
    private String name;

    @Size(max = 1000, message = "Адреса не довша за 1000 символів")
    private String address;

    @DecimalMin(value = "-90", message = "Широта від -90 до 90")
    @DecimalMax(value = "90", message = "Широта від -90 до 90")
    @Digits(integer = 3, fraction = 6, message = "Не більше 6 знаків після коми")
    private BigDecimal latitude;

    @DecimalMin(value = "-180", message = "Довгота від -180 до 180")
    @DecimalMax(value = "180", message = "Довгота від -180 до 180")
    @Digits(integer = 3, fraction = 6, message = "Не більше 6 знаків після коми")
    private BigDecimal longitude;

    @DecimalMin(value = "0.00", message = "Витрати не можуть бути від'ємними")
    @Digits(integer = 10, fraction = 2, message = "Не більше 10 цифр до коми і 2 після")
    private BigDecimal budget = BigDecimal.ZERO;

    /** Формат поля input type="datetime-local". */
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime departureDate;

    @Min(value = 0, message = "Тривалість не може бути від'ємною")
    @Max(value = 720, message = "Тривалість не більше 720 годин")
    private Integer durationH;

    @Size(max = 2000, message = "Примітки не довші за 2000 символів")
    private String notes;

    public static LocationForm from(Location l) {
        LocationForm f = new LocationForm();
        f.name = l.getName();
        f.address = l.getAddress();
        f.latitude = l.getLatitude();
        f.longitude = l.getLongitude();
        f.budget = l.getBudget();
        f.departureDate = l.getDepartureDate();
        f.durationH = l.getDurationH();
        f.notes = l.getNotes();
        return f;
    }

    public LocationCommand toCommand() {
        return new LocationCommand(name, address, latitude, longitude, budget, departureDate, durationH, notes);
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    public LocalDateTime getDepartureDate() { return departureDate; }
    public void setDepartureDate(LocalDateTime departureDate) { this.departureDate = departureDate; }
    public Integer getDurationH() { return durationH; }
    public void setDurationH(Integer durationH) { this.durationH = durationH; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
