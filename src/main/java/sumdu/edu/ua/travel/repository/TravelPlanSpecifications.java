package sumdu.edu.ua.travel.repository;

import org.springframework.data.jpa.domain.Specification;
import sumdu.edu.ua.travel.domain.TravelPlan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Умови пошуку й фільтрації планів подорожей (JPA Criteria API). */
public final class TravelPlanSpecifications {

    private TravelPlanSpecifications() {
    }

    public static Specification<TravelPlan> isPublic() {
        return (root, query, cb) -> cb.isTrue(root.get("publicPlan"));
    }

    public static Specification<TravelPlan> ownedBy(UUID userId) {
        return (root, query, cb) -> cb.equal(root.get("owner").get("id"), userId);
    }

    public static Specification<TravelPlan> publicOrOwnedBy(UUID userId) {
        return isPublic().or(ownedBy(userId));
    }

    /** Пошук тексту в назві або описі без урахування регістру. */
    public static Specification<TravelPlan> textContains(String text) {
        return (root, query, cb) -> {
            String pattern = "%" + text.toLowerCase().trim() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern));
        };
    }

    public static Specification<TravelPlan> currencyIs(String currency) {
        return (root, query, cb) -> cb.equal(root.get("currency"), currency);
    }

    /** Подорожі, що починаються не раніше вказаної дати. */
    public static Specification<TravelPlan> startsFrom(LocalDate from) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("startDate"), from);
    }

    /** Подорожі, що завершуються не пізніше вказаної дати. */
    public static Specification<TravelPlan> endsBy(LocalDate to) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("endDate"), to);
    }

    public static Specification<TravelPlan> budgetAtLeast(BigDecimal min) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("budget"), min);
    }

    public static Specification<TravelPlan> budgetAtMost(BigDecimal max) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("budget"), max);
    }
}
