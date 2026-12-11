package sumdu.edu.ua.travel.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Дані для створення або зміни плану подорожі. */
public record PlanCommand(String title, String description, LocalDate startDate, LocalDate endDate,
                          BigDecimal budget, String currency, boolean publicPlan) {
}
