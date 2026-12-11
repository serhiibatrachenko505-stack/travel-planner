package sumdu.edu.ua.travel.service.exception;

/**
 * Порушення правила предметної області (наприклад, дата завершення раніше дати початку).
 * field — назва поля форми, до якого належить помилка (або null для загальної помилки).
 */
public class BusinessRuleException extends RuntimeException {

    private final String field;

    public BusinessRuleException(String field, String message) {
        super(message);
        this.field = field;
    }

    public BusinessRuleException(String message) {
        this(null, message);
    }

    public String getField() {
        return field;
    }
}
