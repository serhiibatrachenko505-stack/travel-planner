package sumdu.edu.ua.travel.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.stereotype.Component;

/** Журналювання подій безпеки: успішні та невдалі входи, відмови в доступі. */
@Component
public class AuthenticationEventsLogger {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationEventsLogger.class);

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        log.info("Login success: user={}", event.getAuthentication().getName());
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        log.warn("Login failed: user={}, reason={}",
                event.getAuthentication().getName(), event.getException().getMessage());
    }

    @EventListener
    public void onDenied(AuthorizationDeniedEvent<?> event) {
        var auth = event.getAuthentication().get();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            log.warn("Access denied for user={}", auth.getName());
        }
    }
}
