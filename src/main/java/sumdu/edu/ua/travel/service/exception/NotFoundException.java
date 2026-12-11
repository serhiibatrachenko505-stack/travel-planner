package sumdu.edu.ua.travel.service.exception;

/** Запитаний план, локацію чи користувача не знайдено. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
