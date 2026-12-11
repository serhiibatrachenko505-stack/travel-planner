package sumdu.edu.ua.travel.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.travel.domain.AppUser;
import sumdu.edu.ua.travel.domain.Role;
import sumdu.edu.ua.travel.repository.UserRepository;
import sumdu.edu.ua.travel.repository.UserSummary;
import sumdu.edu.ua.travel.service.exception.BusinessRuleException;
import sumdu.edu.ua.travel.service.exception.ForbiddenOperationException;
import sumdu.edu.ua.travel.service.exception.NotFoundException;

import java.util.List;
import java.util.UUID;

/** Реєстрація користувачів і адміністрування облікових записів. */
@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    /** Реєстрація нового мандрівника (роль USER), пароль зберігається у вигляді BCrypt-хешу. */
    @Transactional
    public AppUser register(String username, String email, String rawPassword) {
        String name = username.trim();
        String mail = email.trim().toLowerCase();
        if (users.existsByUsernameIgnoreCase(name)) {
            throw new BusinessRuleException("username", "Користувач з таким логіном уже існує");
        }
        if (users.existsByEmailIgnoreCase(mail)) {
            throw new BusinessRuleException("email", "Ця електронна пошта вже використовується");
        }
        AppUser user = users.save(new AppUser(name, mail, passwordEncoder.encode(rawPassword), Role.USER));
        log.info("User registered: username={}, id={}", user.getUsername(), user.getId());
        return user;
    }

    @Transactional(readOnly = true)
    public List<UserSummary> listUsers(Actor actor) {
        requireAdmin(actor);
        return users.findAllWithPlanCount();
    }

    /** Блокування / розблокування облікового запису (заблокований користувач не може увійти). */
    @Transactional
    public void setEnabled(UUID userId, boolean enabled, Actor actor) {
        requireAdmin(actor);
        AppUser user = load(userId);
        if (user.getId().equals(actor.id())) {
            throw new BusinessRuleException("Не можна заблокувати власний обліковий запис");
        }
        user.setEnabled(enabled);
        log.info("User {} {} by {}", user.getUsername(), enabled ? "enabled" : "disabled", actor.username());
    }

    @Transactional
    public void changeRole(UUID userId, Role role, Actor actor) {
        requireAdmin(actor);
        AppUser user = load(userId);
        if (user.getId().equals(actor.id())) {
            throw new BusinessRuleException("Не можна змінити роль власного облікового запису");
        }
        user.setRole(role);
        log.info("User {} role changed to {} by {}", user.getUsername(), role, actor.username());
    }

    private AppUser load(UUID userId) {
        return users.findById(userId).orElseThrow(() -> new NotFoundException("Користувача не знайдено"));
    }

    private static void requireAdmin(Actor actor) {
        if (actor == null || !actor.admin()) {
            throw new ForbiddenOperationException("Дія доступна лише адміністратору");
        }
    }
}
