package sumdu.edu.ua.travel.service.exception;

/** Користувач не має права виконувати дію з цим об'єктом. */
public class ForbiddenOperationException extends RuntimeException {
    public ForbiddenOperationException(String message) {
        super(message);
    }
}
