package sumdu.edu.ua.travel.web.form;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import sumdu.edu.ua.travel.domain.TravelPlan;
import sumdu.edu.ua.travel.service.PlanCommand;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Форма створення / редагування плану подорожі. */
public class PlanForm {

    @NotBlank(message = "Вкажіть назву подорожі")
    @Size(max = 200, message = "Назва не довша за 200 символів")
    private String title;

    @Size(max = 5000, message = "Опис не довший за 5000 символів")
    private String description;

    @NotNull(message = "Вкажіть дату початку")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "Вкажіть дату завершення")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @NotNull(message = "Вкажіть бюджет")
    @DecimalMin(value = "0.00", message = "Бюджет не може бути від'ємним")
    @Digits(integer = 10, fraction = 2, message = "Не більше 10 цифр до коми і 2 після")
    private BigDecimal budget = BigDecimal.ZERO;

    @NotBlank(message = "Оберіть валюту")
    @Pattern(regexp = "UAH|USD|EUR|PLN", message = "Непідтримувана валюта")
    private String currency = "UAH";

    private boolean publicPlan;

    /** Версія плану на момент відкриття форми (оптимістичне блокування). */
    private Integer version;

    public static PlanForm from(TravelPlan plan) {
        PlanForm f = new PlanForm();
        f.title = plan.getTitle();
        f.description = plan.getDescription();
        f.startDate = plan.getStartDate();
        f.endDate = plan.getEndDate();
        f.budget = plan.getBudget();
        f.currency = plan.getCurrency();
        f.publicPlan = plan.isPublicPlan();
        f.version = plan.getVersion();
        return f;
    }

    public PlanCommand toCommand() {
        return new PlanCommand(title, description, startDate, endDate, budget, currency, publicPlan);
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public boolean isPublicPlan() { return publicPlan; }
    public void setPublicPlan(boolean publicPlan) { this.publicPlan = publicPlan; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
}
