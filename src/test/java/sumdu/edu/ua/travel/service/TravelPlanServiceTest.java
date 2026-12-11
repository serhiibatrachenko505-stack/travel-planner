package sumdu.edu.ua.travel.service;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import sumdu.edu.ua.travel.domain.AppUser;
import sumdu.edu.ua.travel.domain.Role;
import sumdu.edu.ua.travel.domain.TravelPlan;
import sumdu.edu.ua.travel.repository.LocationRepository;
import sumdu.edu.ua.travel.repository.TravelPlanRepository;
import sumdu.edu.ua.travel.repository.UserRepository;
import sumdu.edu.ua.travel.service.exception.BusinessRuleException;
import sumdu.edu.ua.travel.service.exception.ForbiddenOperationException;
import sumdu.edu.ua.travel.service.exception.PlanVersionConflictException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TravelPlanServiceTest {

    private TravelPlanRepository plans;
    private LocationRepository locations;
    private UserRepository users;
    private TravelPlanService service;

    private final UUID ownerId = UUID.randomUUID();
    private final UUID planId = UUID.randomUUID();
    private TravelPlan plan;

    @BeforeEach
    void setUp() {
        plans = mock(TravelPlanRepository.class);
        locations = mock(LocationRepository.class);
        users = mock(UserRepository.class);
        service = new TravelPlanService(plans, locations, users, new SimpleMeterRegistry());

        AppUser owner = new AppUser("owner", "owner@test", "x", Role.USER);
        ReflectionTestUtils.setField(owner, "id", ownerId);
        plan = new TravelPlan(owner);
        ReflectionTestUtils.setField(plan, "id", planId);
        ReflectionTestUtils.setField(plan, "version", 3);
        plan.setTitle("Plan");
        plan.setStartDate(LocalDate.of(2027, 6, 1));
        plan.setEndDate(LocalDate.of(2027, 6, 5));
        plan.setBudget(new BigDecimal("1000"));
        plan.setCurrency("UAH");
        plan.setPublicPlan(false);
        when(plans.findWithOwnerById(planId)).thenReturn(Optional.of(plan));
        when(locations.findByTravelPlanIdOrderByVisitOrderAsc(planId)).thenReturn(List.of());
    }

    private static PlanCommand command(LocalDate start, LocalDate end) {
        return new PlanCommand("Новий план", null, start, end, new BigDecimal("500"), "UAH", false);
    }

    @Test
    void createRejectsEndDateBeforeStartDate() {
        Actor actor = new Actor(ownerId, "owner", false);
        BusinessRuleException e = assertThrows(BusinessRuleException.class,
                () -> service.create(command(LocalDate.of(2027, 6, 10), LocalDate.of(2027, 6, 1)), actor));
        assertEquals("endDate", e.getField());
        verify(plans, never()).save(any());
    }

    @Test
    void anonymousCannotCreatePlan() {
        assertThrows(ForbiddenOperationException.class,
                () -> service.create(command(LocalDate.of(2027, 6, 1), LocalDate.of(2027, 6, 2)), Actor.ANONYMOUS));
    }

    @Test
    void otherUserCannotUpdatePlan() {
        Actor stranger = new Actor(UUID.randomUUID(), "stranger", false);
        assertThrows(ForbiddenOperationException.class,
                () -> service.update(planId, command(LocalDate.of(2027, 6, 1), LocalDate.of(2027, 6, 2)), 3, stranger));
        verify(plans, never()).saveAndFlush(any());
    }

    @Test
    void adminCanUpdateAnyPlan() {
        Actor admin = new Actor(UUID.randomUUID(), "admin", true);
        when(plans.saveAndFlush(plan)).thenReturn(plan);
        service.update(planId, command(LocalDate.of(2027, 6, 1), LocalDate.of(2027, 6, 2)), 3, admin);
        assertEquals("Новий план", plan.getTitle());
    }

    @Test
    void staleVersionCausesConflict() {
        Actor owner = new Actor(ownerId, "owner", false);
        assertThrows(PlanVersionConflictException.class,
                () -> service.update(planId, command(LocalDate.of(2027, 6, 1), LocalDate.of(2027, 6, 2)), 2, owner));
    }

    @Test
    void privatePlanIsHiddenFromOtherUsers() {
        Actor stranger = new Actor(UUID.randomUUID(), "stranger", false);
        assertThrows(ForbiddenOperationException.class, () -> service.getDetails(planId, stranger));
        assertThrows(ForbiddenOperationException.class, () -> service.getDetails(planId, Actor.ANONYMOUS));
    }

    @Test
    void ownerSeesPrivatePlanAndCanEdit() {
        PlanDetails details = service.getDetails(planId, new Actor(ownerId, "owner", false));
        assertTrue(details.isCanEdit());
        assertTrue(details.isOwner());
    }
}
