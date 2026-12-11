package sumdu.edu.ua.travel.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import sumdu.edu.ua.travel.domain.AppUser;
import sumdu.edu.ua.travel.domain.Location;
import sumdu.edu.ua.travel.domain.TravelPlan;
import sumdu.edu.ua.travel.repository.LocationRepository;
import sumdu.edu.ua.travel.repository.TravelPlanRepository;
import sumdu.edu.ua.travel.repository.UserRepository;
import sumdu.edu.ua.travel.service.exception.BusinessRuleException;
import sumdu.edu.ua.travel.service.exception.ForbiddenOperationException;
import sumdu.edu.ua.travel.service.exception.NotFoundException;
import sumdu.edu.ua.travel.service.exception.PlanVersionConflictException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static sumdu.edu.ua.travel.repository.TravelPlanSpecifications.budgetAtLeast;
import static sumdu.edu.ua.travel.repository.TravelPlanSpecifications.budgetAtMost;
import static sumdu.edu.ua.travel.repository.TravelPlanSpecifications.currencyIs;
import static sumdu.edu.ua.travel.repository.TravelPlanSpecifications.endsBy;
import static sumdu.edu.ua.travel.repository.TravelPlanSpecifications.isPublic;
import static sumdu.edu.ua.travel.repository.TravelPlanSpecifications.ownedBy;
import static sumdu.edu.ua.travel.repository.TravelPlanSpecifications.publicOrOwnedBy;
import static sumdu.edu.ua.travel.repository.TravelPlanSpecifications.startsFrom;
import static sumdu.edu.ua.travel.repository.TravelPlanSpecifications.textContains;

/**
 * Бізнес-логіка планів подорожей: пошук, перегляд, створення, зміна, видалення, копіювання.
 * Тут же перевіряються права доступу:
 *  - публічний план бачать усі, приватний — лише власник і адміністратор;
 *  - змінювати й видаляти план може лише власник або адміністратор.
 */
@Service
public class TravelPlanService {

    public static final List<String> CURRENCIES = List.of("UAH", "USD", "EUR", "PLN");

    private static final Logger log = LoggerFactory.getLogger(TravelPlanService.class);

    private final TravelPlanRepository plans;
    private final LocationRepository locations;
    private final UserRepository users;
    private final Counter plansCreated;
    private final Counter plansCopied;

    public TravelPlanService(TravelPlanRepository plans, LocationRepository locations, UserRepository users,
                             MeterRegistry meterRegistry) {
        this.plans = plans;
        this.locations = locations;
        this.users = users;
        this.plansCreated = Counter.builder("travel.plans.created")
                .description("Кількість створених планів подорожей").register(meterRegistry);
        this.plansCopied = Counter.builder("travel.plans.copied")
                .description("Кількість скопійованих планів").register(meterRegistry);
    }

    // ---------------------------------------------------------------- читання

    @Transactional(readOnly = true)
    public Page<TravelPlan> search(PlanSearchCriteria criteria, Actor actor, Pageable pageable) {
        Specification<TravelPlan> spec = visibility(criteria.scope(), actor);
        if (StringUtils.hasText(criteria.text())) {
            spec = spec.and(textContains(criteria.text()));
        }
        if (StringUtils.hasText(criteria.currency())) {
            spec = spec.and(currencyIs(criteria.currency()));
        }
        if (criteria.from() != null) {
            spec = spec.and(startsFrom(criteria.from()));
        }
        if (criteria.to() != null) {
            spec = spec.and(endsBy(criteria.to()));
        }
        if (criteria.minBudget() != null) {
            spec = spec.and(budgetAtLeast(criteria.minBudget()));
        }
        if (criteria.maxBudget() != null) {
            spec = spec.and(budgetAtMost(criteria.maxBudget()));
        }
        return plans.findAll(spec, pageable);
    }

    private Specification<TravelPlan> visibility(PlanScope scope, Actor actor) {
        PlanScope s = scope == null ? PlanScope.VISIBLE : scope;
        if (s == PlanScope.MINE) {
            if (!actor.isAuthenticated()) {
                throw new ForbiddenOperationException("Щоб переглянути власні плани, увійдіть до системи");
            }
            return ownedBy(actor.id());
        }
        if (s == PlanScope.PUBLIC || !actor.isAuthenticated()) {
            return isPublic();
        }
        if (actor.admin()) {
            return (root, query, cb) -> cb.conjunction();      // адміністратор бачить усі плани
        }
        return publicOrOwnedBy(actor.id());
    }

    @Transactional(readOnly = true)
    public List<TravelPlan> latestPublic() {
        return plans.findTop6ByPublicPlanTrueOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public PlanDetails getDetails(UUID planId, Actor actor) {
        TravelPlan plan = loadPlan(planId);
        if (!canView(plan, actor)) {
            throw new ForbiddenOperationException("Це приватний план іншого користувача");
        }
        List<Location> route = locations.findByTravelPlanIdOrderByVisitOrderAsc(planId);
        return new PlanDetails(plan, route, RouteCalculator.summarize(plan, route),
                canEdit(plan, actor), plan.isOwnedBy(actor.id()));
    }

    /** План для форми редагування — лише для тих, хто має право його змінювати. */
    @Transactional(readOnly = true)
    public TravelPlan getForEdit(UUID planId, Actor actor) {
        TravelPlan plan = loadPlan(planId);
        requireEditPermission(plan, actor);
        return plan;
    }

    // ---------------------------------------------------------------- зміни

    @Transactional
    public TravelPlan create(PlanCommand cmd, Actor actor) {
        requireAuthenticated(actor);
        validate(cmd);
        AppUser owner = users.findById(actor.id())
                .orElseThrow(() -> new NotFoundException("Користувача не знайдено"));

        TravelPlan plan = new TravelPlan(owner);
        apply(plan, cmd);
        TravelPlan saved = plans.save(plan);
        plansCreated.increment();
        log.info("Plan created: id={}, title='{}', owner={}", saved.getId(), saved.getTitle(), actor.username());
        return saved;
    }

    @Transactional
    public TravelPlan update(UUID planId, PlanCommand cmd, Integer expectedVersion, Actor actor) {
        TravelPlan plan = loadPlan(planId);
        requireEditPermission(plan, actor);
        if (expectedVersion != null && !Objects.equals(plan.getVersion(), expectedVersion)) {
            log.warn("Plan {} version conflict: expected {}, actual {} (user {})",
                    planId, expectedVersion, plan.getVersion(), actor.username());
            throw new PlanVersionConflictException(
                    "План уже змінив інший користувач. Відкрийте форму ще раз, щоб побачити актуальні дані.");
        }
        validate(cmd);

        // нові дати не повинні «відрізати» вже заплановані відвідування
        List<Location> outside = locations.findByTravelPlanIdOrderByVisitOrderAsc(planId).stream()
                .filter(l -> l.getDepartureDate() != null)
                .filter(l -> l.getDepartureDate().toLocalDate().isBefore(cmd.startDate())
                        || l.getDepartureDate().toLocalDate().isAfter(cmd.endDate()))
                .toList();
        if (!outside.isEmpty()) {
            throw new BusinessRuleException("startDate", "Локація «" + outside.get(0).getName()
                    + "» запланована поза новими датами подорожі. Спочатку змініть її дату.");
        }

        apply(plan, cmd);
        TravelPlan saved = plans.saveAndFlush(plan);
        log.info("Plan updated: id={}, version={}, by={}", planId, saved.getVersion(), actor.username());
        return saved;
    }

    @Transactional
    public void delete(UUID planId, Actor actor) {
        TravelPlan plan = loadPlan(planId);
        requireEditPermission(plan, actor);
        plans.delete(plan);
        log.info("Plan deleted: id={}, title='{}', by={}", planId, plan.getTitle(), actor.username());
    }

    /** Копіює доступний план (разом із маршрутом) у власні приватні плани користувача. */
    @Transactional
    public TravelPlan copy(UUID planId, Actor actor) {
        requireAuthenticated(actor);
        TravelPlan source = loadPlan(planId);
        if (!canView(source, actor)) {
            throw new ForbiddenOperationException("Цей план недоступний для копіювання");
        }
        AppUser owner = users.findById(actor.id())
                .orElseThrow(() -> new NotFoundException("Користувача не знайдено"));

        TravelPlan copy = new TravelPlan(owner);
        String title = source.getTitle() + " (копія)";
        copy.setTitle(title.length() > 200 ? title.substring(0, 200) : title);
        copy.setDescription(source.getDescription());
        copy.setStartDate(source.getStartDate());
        copy.setEndDate(source.getEndDate());
        copy.setBudget(source.getBudget());
        copy.setCurrency(source.getCurrency());
        copy.setPublicPlan(false);

        for (Location l : locations.findByTravelPlanIdOrderByVisitOrderAsc(planId)) {
            Location c = new Location(copy);
            c.setName(l.getName());
            c.setAddress(l.getAddress());
            c.setLatitude(l.getLatitude());
            c.setLongitude(l.getLongitude());
            c.setVisitOrder(l.getVisitOrder());
            c.setBudget(l.getBudget());
            c.setDepartureDate(l.getDepartureDate());
            c.setDurationH(l.getDurationH());
            c.setNotes(l.getNotes());
            copy.getLocations().add(c);
        }
        TravelPlan saved = plans.save(copy);
        plansCopied.increment();
        log.info("Plan copied: source={}, copy={}, user={}", planId, saved.getId(), actor.username());
        return saved;
    }

    // ---------------------------------------------------------------- правила доступу

    public boolean canView(TravelPlan plan, Actor actor) {
        return plan.isPublicPlan() || actor.admin() || plan.isOwnedBy(actor.id());
    }

    public boolean canEdit(TravelPlan plan, Actor actor) {
        return actor.admin() || plan.isOwnedBy(actor.id());
    }

    /** Використовується також сервісом локацій. */
    public TravelPlan loadPlanForEdit(UUID planId, Actor actor) {
        TravelPlan plan = loadPlan(planId);
        requireEditPermission(plan, actor);
        return plan;
    }

    private TravelPlan loadPlan(UUID planId) {
        return plans.findWithOwnerById(planId)
                .orElseThrow(() -> new NotFoundException("План подорожі не знайдено"));
    }

    private void requireEditPermission(TravelPlan plan, Actor actor) {
        requireAuthenticated(actor);
        if (!canEdit(plan, actor)) {
            log.warn("Forbidden: user {} tried to modify plan {} of {}",
                    actor.username(), plan.getId(), plan.getOwner().getUsername());
            throw new ForbiddenOperationException("Змінювати план може лише його власник або адміністратор");
        }
    }

    private static void requireAuthenticated(Actor actor) {
        if (actor == null || !actor.isAuthenticated()) {
            throw new ForbiddenOperationException("Дія доступна лише зареєстрованим користувачам");
        }
    }

    // ---------------------------------------------------------------- валідація

    static void validate(PlanCommand cmd) {
        if (cmd.startDate() != null && cmd.endDate() != null && cmd.endDate().isBefore(cmd.startDate())) {
            throw new BusinessRuleException("endDate", "Дата завершення не може передувати даті початку");
        }
        if (cmd.budget() != null && cmd.budget().signum() < 0) {
            throw new BusinessRuleException("budget", "Бюджет не може бути від'ємним");
        }
        if (!CURRENCIES.contains(cmd.currency())) {
            throw new BusinessRuleException("currency", "Непідтримувана валюта");
        }
    }

    private static void apply(TravelPlan plan, PlanCommand cmd) {
        plan.setTitle(cmd.title().trim());
        plan.setDescription(StringUtils.hasText(cmd.description()) ? cmd.description().trim() : null);
        plan.setStartDate(cmd.startDate());
        plan.setEndDate(cmd.endDate());
        plan.setBudget(cmd.budget() == null ? BigDecimal.ZERO : cmd.budget());
        plan.setCurrency(cmd.currency());
        plan.setPublicPlan(cmd.publicPlan());
    }
}
