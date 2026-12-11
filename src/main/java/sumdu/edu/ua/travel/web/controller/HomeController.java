package sumdu.edu.ua.travel.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import sumdu.edu.ua.travel.service.TravelPlanService;

/** Головна сторінка: короткий опис системи та останні публічні плани. */
@Controller
public class HomeController {

    private final TravelPlanService planService;

    public HomeController(TravelPlanService planService) {
        this.planService = planService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("latestPlans", planService.latestPublic());
        return "index";
    }
}
