package sumdu.edu.ua.travel.web.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sumdu.edu.ua.travel.domain.Location;
import sumdu.edu.ua.travel.security.AppUserPrincipal;
import sumdu.edu.ua.travel.service.Actor;
import sumdu.edu.ua.travel.service.LocationService;
import sumdu.edu.ua.travel.service.exception.BusinessRuleException;
import sumdu.edu.ua.travel.web.form.LocationForm;

import java.util.UUID;

/** Маршрут плану: додавання, редагування, видалення локацій і зміна порядку відвідування. */
@Controller
@RequestMapping("/plans/{planId}/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping("/new")
    public String createForm(@PathVariable UUID planId, @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        model.addAttribute("plan", locationService.getPlanForEdit(planId, AppUserPrincipal.toActor(principal)));
        model.addAttribute("form", new LocationForm());
        model.addAttribute("locationId", null);
        return "locations/form";
    }

    @PostMapping
    public String create(@PathVariable UUID planId, @Valid @ModelAttribute("form") LocationForm form,
                         BindingResult binding, @AuthenticationPrincipal AppUserPrincipal principal,
                         Model model, RedirectAttributes redirect) {
        Actor actor = AppUserPrincipal.toActor(principal);
        if (!binding.hasErrors()) {
            try {
                Location saved = locationService.add(planId, form.toCommand(), actor);
                redirect.addFlashAttribute("success",
                        "Локацію «" + saved.getName() + "» додано на позицію " + saved.getVisitOrder());
                return "redirect:/plans/" + planId;
            } catch (BusinessRuleException e) {
                FormErrors.reject(binding, e);
            }
        }
        model.addAttribute("plan", locationService.getPlanForEdit(planId, actor));
        model.addAttribute("locationId", null);
        return "locations/form";
    }

    @GetMapping("/{locationId}/edit")
    public String editForm(@PathVariable UUID planId, @PathVariable UUID locationId,
                           @AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        Actor actor = AppUserPrincipal.toActor(principal);
        Location location = locationService.getForEdit(planId, locationId, actor);
        model.addAttribute("plan", locationService.getPlanForEdit(planId, actor));
        model.addAttribute("form", LocationForm.from(location));
        model.addAttribute("locationId", locationId);
        return "locations/form";
    }

    @PostMapping("/{locationId}")
    public String update(@PathVariable UUID planId, @PathVariable UUID locationId,
                         @Valid @ModelAttribute("form") LocationForm form, BindingResult binding,
                         @AuthenticationPrincipal AppUserPrincipal principal,
                         Model model, RedirectAttributes redirect) {
        Actor actor = AppUserPrincipal.toActor(principal);
        if (!binding.hasErrors()) {
            try {
                locationService.update(planId, locationId, form.toCommand(), actor);
                redirect.addFlashAttribute("success", "Локацію оновлено");
                return "redirect:/plans/" + planId;
            } catch (BusinessRuleException e) {
                FormErrors.reject(binding, e);
            }
        }
        model.addAttribute("plan", locationService.getPlanForEdit(planId, actor));
        model.addAttribute("locationId", locationId);
        return "locations/form";
    }

    @PostMapping("/{locationId}/delete")
    public String delete(@PathVariable UUID planId, @PathVariable UUID locationId,
                         @AuthenticationPrincipal AppUserPrincipal principal, RedirectAttributes redirect) {
        locationService.delete(planId, locationId, AppUserPrincipal.toActor(principal));
        redirect.addFlashAttribute("success", "Локацію видалено, порядок маршруту оновлено");
        return "redirect:/plans/" + planId;
    }

    @PostMapping("/{locationId}/move")
    public String move(@PathVariable UUID planId, @PathVariable UUID locationId,
                       @RequestParam LocationService.Direction direction,
                       @AuthenticationPrincipal AppUserPrincipal principal, RedirectAttributes redirect) {
        try {
            locationService.move(planId, locationId, direction, AppUserPrincipal.toActor(principal));
        } catch (BusinessRuleException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/plans/" + planId;
    }
}
