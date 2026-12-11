package sumdu.edu.ua.travel.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Дані для створення або зміни локації маршруту. */
public record LocationCommand(String name, String address, BigDecimal latitude, BigDecimal longitude,
                              BigDecimal budget, LocalDateTime departureDate, Integer durationH, String notes) {
}
