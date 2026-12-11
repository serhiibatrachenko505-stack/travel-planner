package sumdu.edu.ua.travel.web.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sumdu.edu.ua.travel.actuator.SystemStatusService;
import sumdu.edu.ua.travel.domain.Role;
import sumdu.edu.ua.travel.security.AppUserPrincipal;
import sumdu.edu.ua.travel.service.UserService;
import sumdu.edu.ua.travel.service.exception.BusinessRuleException;

import java.util.UUID;

/** Адміністрування: користувачі та стан застосунку (дані Spring Boot Actuator). */
@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final SystemStatusService systemStatus;

    public AdminController(UserService userService, SystemStatusService systemStatus) {
        this.userService = userService;
        this.systemStatus = systemStatus;
    }

    @GetMapping("/users")
    public String users(@AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        model.addAttribute("users", userService.listUsers(AppUserPrincipal.toActor(principal)));
        model.addAttribute("roles", Role.values());
        model.addAttribute("currentUserId", principal.getId());
        return "admin/users";
    }

    @PostMapping("/users/{id}/enabled")
    public String setEnabled(@PathVariable UUID id, @RequestParam boolean enabled,
                             @AuthenticationPrincipal AppUserPrincipal principal, RedirectAttributes redirect) {
        try {
            userService.setEnabled(id, enabled, AppUserPrincipal.toActor(principal));
            redirect.addFlashAttribute("success", enabled ? "Користувача розблоковано" : "Користувача заблоковано");
        } catch (BusinessRuleException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable UUID id, @RequestParam Role role,
                             @AuthenticationPrincipal AppUserPrincipal principal, RedirectAttributes redirect) {
        try {
            userService.changeRole(id, role, AppUserPrincipal.toActor(principal));
            redirect.addFlashAttribute("success", "Роль змінено на " + role);
        } catch (BusinessRuleException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/system")
    public String system(Model model) {
        model.addAttribute("status", systemStatus.snapshot());
        return "admin/system";
    }
}
