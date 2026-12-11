package sumdu.edu.ua.travel.web.form;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import sumdu.edu.ua.travel.service.PlanScope;
import sumdu.edu.ua.travel.service.PlanSearchCriteria;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/** Параметри пошуку, фільтрації, сортування та сторінки у списку планів. */
public class PlanFilter {

    public static final int PAGE_SIZE = 9;

    /** Дозволені варіанти сортування: код у URL -> сортування. */
    private static final Map<String, Sort> SORTS = Map.of(
            "start", Sort.by("startDate").ascending(),
            "startDesc", Sort.by("startDate").descending(),
            "budget", Sort.by("budget").ascending(),
            "budgetDesc", Sort.by("budget").descending(),
            "title", Sort.by("title").ascending(),
            "newest", Sort.by("createdAt").descending());

    private String q;
    private String currency;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate from;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate to;
    private BigDecimal minBudget;
    private BigDecimal maxBudget;
    private PlanScope scope = PlanScope.VISIBLE;
    private String sort = "start";
    private int page = 0;

    public PlanSearchCriteria toCriteria() {
        return new PlanSearchCriteria(q, currency, from, to, minBudget, maxBudget, scope);
    }

    public Pageable toPageable() {
        Sort s = SORTS.getOrDefault(sort, SORTS.get("start")).and(Sort.by("id"));
        return PageRequest.of(Math.max(page, 0), PAGE_SIZE, s);
    }

    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public LocalDate getFrom() { return from; }
    public void setFrom(LocalDate from) { this.from = from; }
    public LocalDate getTo() { return to; }
    public void setTo(LocalDate to) { this.to = to; }
    public BigDecimal getMinBudget() { return minBudget; }
    public void setMinBudget(BigDecimal minBudget) { this.minBudget = minBudget; }
    public BigDecimal getMaxBudget() { return maxBudget; }
    public void setMaxBudget(BigDecimal maxBudget) { this.maxBudget = maxBudget; }
    public PlanScope getScope() { return scope; }
    public void setScope(PlanScope scope) { this.scope = scope; }
    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
}
