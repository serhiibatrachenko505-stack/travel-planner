package sumdu.edu.ua.travel.web.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sumdu.edu.ua.travel.domain.Location;
import sumdu.edu.ua.travel.domain.TravelPlan;
import sumdu.edu.ua.travel.security.AppUserPrincipal;
import sumdu.edu.ua.travel.service.Actor;
import sumdu.edu.ua.travel.service.PlanDetails;
import sumdu.edu.ua.travel.service.PlanScope;
import sumdu.edu.ua.travel.service.TravelPlanService;
import sumdu.edu.ua.travel.service.exception.BusinessRuleException;
import sumdu.edu.ua.travel.service.exception.PlanVersionConflictException;
import sumdu.edu.ua.travel.web.form.PlanFilter;
import sumdu.edu.ua.travel.web.form.PlanForm;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Плани подорожей: пошук, перегляд, створення, редагування, видалення, копіювання. */
@Controller
@RequestMapping("/plans")
public class PlanController {

    private final TravelPlanService planService;

    public PlanController(TravelPlanService planService) {
        this.planService = planService;
    }

    @ModelAttribute("currencies")
    public List<String> currencies() {
        return TravelPlanService.CURRENCIES;
    }

    @GetMapping
    public String list(@ModelAttribute("filter") PlanFilter filter,
                       @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        Actor actor = AppUserPrincipal.toActor(principal);
        if (filter.getScope() == PlanScope.MINE && !actor.isAuthenticated()) {
            return "redirect:/login";
        }
        Page<TravelPlan> page = planService.search(filter.toCriteria(), actor, filter.toPageable());
        model.addAttribute("page", page);
        model.addAttribute("scopes", PlanScope.values());
        return "plans/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        PlanDetails details = planService.getDetails(id, AppUserPrincipal.toActor(principal));
        model.addAttribute("details", details);
        model.addAttribute("mapPoints", mapPoints(details.getLocations()));
        return "plans/view";
    }

    /** Точки маршруту для карти Leaflet на сторінці плану (лише локації з координатами). */
    private static List<Map<String, Object>> mapPoints(List<Location> locations) {
        List<Map<String, Object>> points = new ArrayList<>();
        for (Location l : locations) {
            if (l.hasCoordinates()) {
                Map<String, Object> p = new LinkedHashMap<>();
                p.put("order", l.getVisitOrder());
                p.put("name", l.getName());
                p.put("lat", l.getLatitude().doubleValue());
                p.put("lon", l.getLongitude().doubleValue());
                points.add(p);
            }
        }
        return points;
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new PlanForm());
        model.addAttribute("planId", null);
        return "plans/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") PlanForm form, BindingResult binding,
                         @AuthenticationPrincipal AppUserPrincipal principal,
                         Model model, RedirectAttributes redirect) {
        model.addAttribute("planId", null);
        if (binding.hasErrors()) {
            return "plans/form";
        }
        try {
            TravelPlan plan = planService.create(form.toCommand(), AppUserPrincipal.toActor(principal));
            redirect.addFlashAttribute("success", "План «" + plan.getTitle() + "» створено. Додайте локації маршруту.");
            return "redirect:/plans/" + plan.getId();
        } catch (BusinessRuleException e) {
            FormErrors.reject(binding, e);
            return "plans/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        TravelPlan plan = planService.getForEdit(id, AppUserPrincipal.toActor(principal));
        model.addAttribute("form", PlanForm.from(plan));
        model.addAttribute("planId", id);
        return "plans/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable UUID id, @Valid @ModelAttribute("form") PlanForm form, BindingResult binding,
                         @AuthenticationPrincipal AppUserPrincipal principal,
                         Model model, RedirectAttributes redirect) {
        model.addAttribute("planId", id);
        if (binding.hasErrors()) {
            return "plans/form";
        }
        try {
            planService.update(id, form.toCommand(), form.getVersion(), AppUserPrincipal.toActor(principal));
        } catch (BusinessRuleException e) {
            FormErrors.reject(binding, e);
            return "plans/form";
        } catch (PlanVersionConflictException | ObjectOptimisticLockingFailureException e) {
            binding.reject("conflict", e instanceof PlanVersionConflictException
                    ? e.getMessage()
                    : "План одночасно змінив інший користувач. Відкрийте форму ще раз.");
            return "plans/form";
        }
        redirect.addFlashAttribute("success", "Зміни збережено");
        return "redirect:/plans/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal,
                         RedirectAttributes redirect) {
        planService.delete(id, AppUserPrincipal.toActor(principal));
        redirect.addFlashAttribute("success", "План видалено");
        return "redirect:/plans?scope=MINE";
    }

    @PostMapping("/{id}/copy")
    public String copy(@PathVariable UUID id, @AuthenticationPrincipal AppUserPrincipal principal,
                       RedirectAttributes redirect) {
        TravelPlan copy = planService.copy(id, AppUserPrincipal.toActor(principal));
        redirect.addFlashAttribute("success", "План скопійовано у ваші плани. Тепер його можна змінювати.");
        return "redirect:/plans/" + copy.getId();
    }
}
