package sumdu.edu.ua.travel.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import sumdu.edu.ua.travel.domain.AppUser;
import sumdu.edu.ua.travel.domain.Role;
import sumdu.edu.ua.travel.service.Actor;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/** Автентифікований користувач у контексті Spring Security. */
public class AppUserPrincipal implements UserDetails {

    private final UUID id;
    private final String username;
    private final String password;
    private final Role role;
    private final boolean enabled;

    public AppUserPrincipal(AppUser user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.password = user.getPassword();
        this.role = user.getRole();
        this.enabled = user.isEnabled();
    }

    /** Перетворення на Actor для сервісного шару; для анонімного відвідувача — Actor.ANONYMOUS. */
    public static Actor toActor(AppUserPrincipal principal) {
        return principal == null ? Actor.ANONYMOUS : new Actor(principal.id, principal.username, principal.role == Role.ADMIN);
    }

    public UUID getId() { return id; }
    public Role getRole() { return role; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return username; }
    @Override public boolean isEnabled() { return enabled; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
}
