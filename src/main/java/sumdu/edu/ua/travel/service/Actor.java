package sumdu.edu.ua.travel.service;

import java.util.UUID;

/**
 * Хто виконує дію. Сервіси не залежать від класів Spring Security:
 * контролер перетворює автентифікованого користувача на Actor.
 */
public record Actor(UUID id, String username, boolean admin) {

    public static final Actor ANONYMOUS = new Actor(null, "anonymous", false);

    public boolean isAuthenticated() {
        return id != null;
    }
}
