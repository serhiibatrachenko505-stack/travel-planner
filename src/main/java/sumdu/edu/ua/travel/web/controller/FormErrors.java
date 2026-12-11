package sumdu.edu.ua.travel.web.controller;

import org.springframework.validation.BindingResult;
import sumdu.edu.ua.travel.service.exception.BusinessRuleException;

/** Перенесення помилки бізнес-правила з сервісу у форму (під потрібне поле або загальною помилкою). */
final class FormErrors {

    private FormErrors() {
    }

    static void reject(BindingResult binding, BusinessRuleException e) {
        if (e.getField() != null) {
            binding.rejectValue(e.getField(), "business", e.getMessage());
        } else {
            binding.reject("business", e.getMessage());
        }
    }
}
