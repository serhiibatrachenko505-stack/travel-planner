package sumdu.edu.ua.travel.service.exception;

/** План змінив інший користувач після того, як поточний відкрив форму редагування. */
public class PlanVersionConflictException extends RuntimeException {
    public PlanVersionConflictException(String message) {
        super(message);
    }
}
