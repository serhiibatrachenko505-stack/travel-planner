package sumdu.edu.ua.travel.repository;

import sumdu.edu.ua.travel.domain.Role;

import java.time.LocalDateTime;
import java.util.UUID;

/** Рядок таблиці користувачів на сторінці адміністратора. */
public class UserSummary {

    private final UUID id;
    private final String username;
    private final String email;
    private final Role role;
    private final boolean enabled;
    private final LocalDateTime createdAt;
    private final long planCount;

    public UserSummary(UUID id, String username, String email, Role role, Boolean enabled,
                       LocalDateTime createdAt, Long planCount) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.enabled = Boolean.TRUE.equals(enabled);
        this.createdAt = createdAt;
        this.planCount = planCount == null ? 0 : planCount;
    }

    public UUID getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public boolean isEnabled() { return enabled; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public long getPlanCount() { return planCount; }
}
