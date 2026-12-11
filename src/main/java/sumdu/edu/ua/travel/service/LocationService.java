package sumdu.edu.ua.travel.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import sumdu.edu.ua.travel.domain.Location;
import sumdu.edu.ua.travel.domain.TravelPlan;
import sumdu.edu.ua.travel.repository.LocationRepository;
import sumdu.edu.ua.travel.service.exception.BusinessRuleException;
import sumdu.edu.ua.travel.service.exception.NotFoundException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Бізнес-логіка маршруту: додавання, зміна, видалення локацій і зміна порядку відвідування.
 * Правила предметної області:
 *  - позиція нової локації визначається автоматично (в кінець маршруту);
 *  - номери visit_order у межах плану унікальні й ідуть без пропусків (1, 2, 3, ...);
 *  - дата відвідування має потрапляти в дати подорожі;
 *  - координати вказуються обидві або жодної.
 */
@Service
public class LocationService {

    public enum Direction { UP, DOWN }

    private static final Logger log = LoggerFactory.getLogger(LocationService.class);

    private final LocationRepository locations;
    private final TravelPlanService planService;
    private final Counter locationsAdded;

    public LocationService(LocationRepository locations, TravelPlanService planService, MeterRegistry meterRegistry) {
        this.locations = locations;
        this.planService = planService;
        this.locationsAdded = Counter.builder("travel.locations.added")
                .description("Кількість доданих локацій").register(meterRegistry);
    }

    @Transactional(readOnly = true)
    public Location getForEdit(UUID planId, UUID locationId, Actor actor) {
        planService.loadPlanForEdit(planId, actor);
        return load(planId, locationId);
    }

    @Transactional(readOnly = true)
    public TravelPlan getPlanForEdit(UUID planId, Actor actor) {
        return planService.loadPlanForEdit(planId, actor);
    }

    @Transactional
    public Location add(UUID planId, LocationCommand cmd, Actor actor) {
        TravelPlan plan = planService.loadPlanForEdit(planId, actor);
        validate(plan, cmd);

        Location location = new Location(plan);
        apply(location, cmd);
        location.setVisitOrder(locations.findMaxVisitOrder(planId) + 1);   // автоматично в кінець маршруту
        Location saved = locations.save(location);
        locationsAdded.increment();
        log.info("Location added: plan={}, name='{}', order={}, by={}",
                planId, saved.getName(), saved.getVisitOrder(), actor.username());
        return saved;
    }

    @Transactional
    public Location update(UUID planId, UUID locationId, LocationCommand cmd, Actor actor) {
        TravelPlan plan = planService.loadPlanForEdit(planId, actor);
        Location location = load(planId, locationId);
        validate(plan, cmd);
        apply(location, cmd);
        log.info("Location updated: plan={}, location={}, by={}", planId, locationId, actor.username());
        return locations.save(location);
    }

    @Transactional
    public void delete(UUID planId, UUID locationId, Actor actor) {
        planService.loadPlanForEdit(planId, actor);
        Location location = load(planId, locationId);
        locations.delete(location);
        locations.flush();
        renumber(locations.findByTravelPlanIdOrderByVisitOrderAsc(planId));   // прибираємо «дірку» в нумерації
        log.info("Location deleted: plan={}, name='{}', by={}", planId, location.getName(), actor.username());
    }

    /** Переміщує локацію на одну позицію вгору або вниз у маршруті. */
    @Transactional
    public void move(UUID planId, UUID locationId, Direction direction, Actor actor) {
        planService.loadPlanForEdit(planId, actor);
        List<Location> route = new ArrayList<>(locations.findByTravelPlanIdOrderByVisitOrderAsc(planId));
        int index = indexOf(route, locationId);
        int target = direction == Direction.UP ? index - 1 : index + 1;
        if (target < 0 || target >= route.size()) {
            throw new BusinessRuleException(direction == Direction.UP
                    ? "Локація вже перша в маршруті" : "Локація вже остання в маршруті");
        }
        Location moved = route.remove(index);
        route.add(target, moved);
        renumber(route);
        log.info("Location moved {}: plan={}, name='{}', new position={}",
                direction, planId, moved.getName(), target + 1);
    }

    /**
     * Присвоює локаціям номери 1..n у заданому порядку.
     * Через обмеження UNIQUE (travel_plan_id, visit_order) нумерація виконується у два кроки:
     * спочатку тимчасові великі номери, потім остаточні, — так проміжні стани не конфліктують.
     */
    private void renumber(List<Location> ordered) {
        int tempBase = 1_000_000;
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setVisitOrder(tempBase + i);
        }
        locations.saveAllAndFlush(ordered);
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setVisitOrder(i + 1);
        }
        locations.saveAllAndFlush(ordered);
    }

    private static int indexOf(List<Location> route, UUID locationId) {
        for (int i = 0; i < route.size(); i++) {
            if (route.get(i).getId().equals(locationId)) {
                return i;
            }
        }
        throw new NotFoundException("Локацію не знайдено в цьому плані");
    }

    private Location load(UUID planId, UUID locationId) {
        return locations.findByIdAndTravelPlanId(locationId, planId)
                .orElseThrow(() -> new NotFoundException("Локацію не знайдено в цьому плані"));
    }

    static void validate(TravelPlan plan, LocationCommand cmd) {
        if ((cmd.latitude() == null) != (cmd.longitude() == null)) {
            throw new BusinessRuleException("longitude", "Вкажіть обидві координати або залиште обидва поля порожніми");
        }
        if (cmd.budget() != null && cmd.budget().signum() < 0) {
            throw new BusinessRuleException("budget", "Витрати не можуть бути від'ємними");
        }
        if (cmd.departureDate() != null && !plan.coversDateTime(cmd.departureDate())) {
            throw new BusinessRuleException("departureDate", "Дата відвідування має бути в межах подорожі ("
                    + plan.getStartDate() + " – " + plan.getEndDate() + ")");
        }
    }

    private static void apply(Location location, LocationCommand cmd) {
        location.setName(cmd.name().trim());
        location.setAddress(StringUtils.hasText(cmd.address()) ? cmd.address().trim() : null);
        location.setLatitude(cmd.latitude());
        location.setLongitude(cmd.longitude());
        location.setBudget(cmd.budget() == null ? BigDecimal.ZERO : cmd.budget());
        location.setDepartureDate(cmd.departureDate());
        location.setDurationH(cmd.durationH());
        location.setNotes(StringUtils.hasText(cmd.notes()) ? cmd.notes().trim() : null);
    }
}
