package sumdu.edu.ua.travel.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Критерії пошуку планів. Будь-яке поле може бути null — тоді воно не враховується. */
public record PlanSearchCriteria(String text, String currency, LocalDate from, LocalDate to,
                                 BigDecimal minBudget, BigDecimal maxBudget, PlanScope scope) {
}
