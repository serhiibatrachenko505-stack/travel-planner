package sumdu.edu.ua.travel.web.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import sumdu.edu.ua.travel.service.exception.BusinessRuleException;
import sumdu.edu.ua.travel.service.exception.ForbiddenOperationException;
import sumdu.edu.ua.travel.service.exception.NotFoundException;

/**
 * Централізована обробка помилок вебінтерфейсу: замість stacktrace користувач бачить
 * сторінку з поясненням і правильним HTTP-статусом, а подія записується в журнал.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({NotFoundException.class, MethodArgumentTypeMismatchException.class, NoResourceFoundException.class})
    public String notFound(Exception e, HttpServletRequest request, HttpServletResponse response, Model model) {
        log.info("404 {} {}: {}", request.getMethod(), request.getRequestURI(), e.getMessage());
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("message", e instanceof NotFoundException ? e.getMessage() : "Сторінку не знайдено");
        return "error/404";
    }

    @ExceptionHandler({ForbiddenOperationException.class, AccessDeniedException.class})
    public String forbidden(Exception e, HttpServletRequest request, HttpServletResponse response, Model model) {
        log.warn("403 {} {}: {}", request.getMethod(), request.getRequestURI(), e.getMessage());
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        model.addAttribute("message", e instanceof ForbiddenOperationException
                ? e.getMessage() : "У вас недостатньо прав для цієї дії");
        return "error/403";
    }

    /** Порушення бізнес-правила поза формою (наприклад, у кнопці дії). */
    @ExceptionHandler(BusinessRuleException.class)
    public String businessRule(BusinessRuleException e, HttpServletRequest request, HttpServletResponse response, Model model) {
        log.info("400 {} {}: {}", request.getMethod(), request.getRequestURI(), e.getMessage());
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        model.addAttribute("message", e.getMessage());
        return "error/400";
    }

    @ExceptionHandler(Exception.class)
    public String unexpected(Exception e, HttpServletRequest request, HttpServletResponse response, Model model) {
        if (e instanceof ErrorResponse errorResponse && errorResponse.getStatusCode().is4xxClientError()) {
            // помилки запиту (невірний метод, відсутній параметр тощо) — це не збій застосунку
            log.info("{} {} {}: {}", errorResponse.getStatusCode().value(), request.getMethod(),
                    request.getRequestURI(), e.getMessage());
            response.setStatus(errorResponse.getStatusCode().value());
            model.addAttribute("message", "Некоректний запит");
            return "error/400";
        }
        log.error("500 {} {}", request.getMethod(), request.getRequestURI(), e);
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        model.addAttribute("message", "Під час обробки запиту сталася помилка. Спробуйте ще раз пізніше.");
        return "error/500";
    }
}
