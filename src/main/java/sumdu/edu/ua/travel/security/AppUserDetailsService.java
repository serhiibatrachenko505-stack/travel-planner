package sumdu.edu.ua.travel.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.travel.domain.AppUser;
import sumdu.edu.ua.travel.repository.UserRepository;

/**
 * Завантаження користувачів із БД для Spring Security.
 * UserDetailsPasswordService дозволяє автоматично перехешувати паролі з тестових даних ({noop}) у BCrypt.
 */
@Service
public class AppUserDetailsService implements UserDetailsService, UserDetailsPasswordService {

    private static final Logger log = LoggerFactory.getLogger(AppUserDetailsService.class);

    private final UserRepository users;

    public AppUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        AppUser user = users.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return new AppUserPrincipal(user);
    }

    @Override
    @Transactional
    public UserDetails updatePassword(UserDetails details, String newEncodedPassword) {
        AppUser user = users.findByUsernameIgnoreCase(details.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + details.getUsername()));
        user.setPassword(newEncodedPassword);
        users.save(user);
        log.info("Password hash upgraded for user {}", user.getUsername());
        return new AppUserPrincipal(user);
    }
}
