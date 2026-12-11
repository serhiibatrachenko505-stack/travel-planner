package sumdu.edu.ua.travel.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Інтеграційні тести вебрівня: контролери + безпека + сервіси + БД (H2, ті самі міграції Flyway). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WebFlowTest {

    private static final String KYIV_PLAN_OF_OLENA = "10000000-0000-0000-0000-000000000005";
    private static final String LVIV_PLAN_OF_OLENA = "10000000-0000-0000-0000-000000000002";

    @Autowired
    private MockMvc mvc;

    @Test
    void anonymousSeesOnlyPublicPlans() throws Exception {
        mvc.perform(get("/plans"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Карпати на вихідні")))
                .andExpect(content().string(not(containsString("Європейське турне"))));
    }

    @Test
    void searchByTextFiltersPlans() throws Exception {
        mvc.perform(get("/plans").param("q", "львів"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Львів: кава і архітектура")))
                .andExpect(content().string(not(containsString("Карпати на вихідні"))));
    }

    @Test
    void anonymousIsRedirectedToLoginForNewPlan() throws Exception {
        mvc.perform(get("/plans/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithUserDetails("traveler")
    void userCannotOpenPrivatePlanOfAnotherUser() throws Exception {
        mvc.perform(get("/plans/" + KYIV_PLAN_OF_OLENA)).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("traveler")
    void userCannotDeletePlanOfAnotherUser() throws Exception {
        mvc.perform(post("/plans/" + LVIV_PLAN_OF_OLENA + "/delete").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("traveler")
    void userCannotOpenAdminPages() throws Exception {
        mvc.perform(get("/admin/users")).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("admin")
    void adminSeesUsersAndPrivatePlans() throws Exception {
        mvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("olena")));
        mvc.perform(get("/plans/" + KYIV_PLAN_OF_OLENA)).andExpect(status().isOk());
    }

    @Test
    @WithUserDetails("traveler")
    void invalidPlanFormShowsErrors() throws Exception {
        mvc.perform(post("/plans").with(csrf())
                        .param("title", "Тест")
                        .param("startDate", "2027-05-10")
                        .param("endDate", "2027-05-01")
                        .param("budget", "100")
                        .param("currency", "UAH"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Дата завершення не може передувати даті початку")));
    }

    @Test
    @WithUserDetails("traveler")
    void userCreatesPlanAndAddsLocation() throws Exception {
        MvcResult created = mvc.perform(post("/plans").with(csrf())
                        .param("title", "Тестова подорож")
                        .param("startDate", "2027-09-01")
                        .param("endDate", "2027-09-03")
                        .param("budget", "3000")
                        .param("currency", "UAH"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        String planUrl = created.getResponse().getRedirectedUrl();
        assertTrue(planUrl != null && planUrl.startsWith("/plans/"));

        mvc.perform(post(planUrl + "/locations").with(csrf())
                        .param("name", "Ратуша")
                        .param("latitude", "50.9077")
                        .param("longitude", "34.7981")
                        .param("budget", "200")
                        .param("departureDate", "2027-09-01T10:00"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(get(planUrl))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ратуша")));
    }

    @Test
    void healthEndpointIsPublic() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @WithUserDetails("traveler")
    void metricsAreOnlyForAdmin() throws Exception {
        mvc.perform(get("/actuator/metrics")).andExpect(status().isForbidden());
    }
}
