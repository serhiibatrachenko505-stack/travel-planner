package sumdu.edu.ua.travel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationEventPublisher;
import org.springframework.security.authorization.SpringAuthorizationEventPublisher;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Розмежування доступу:
 *  - гість: головна, список і перегляд публічних планів, вхід, реєстрація, /actuator/health та /actuator/info;
 *  - USER: створення та зміна власних планів і маршрутів, копіювання публічних планів;
 *  - ADMIN: керування всіма планами, користувачами, службові ендпоінти Actuator.
 * Перевірка «власник чи ні» виконується в сервісному шарі.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/favicon.ico", "/error").permitAll()
                .requestMatchers("/actuator/health", "/actuator/health/**", "/actuator/info").permitAll()
                .requestMatchers("/actuator/**", "/admin/**").hasRole("ADMIN")
                .requestMatchers("/login", "/register").permitAll()
                .requestMatchers(HttpMethod.GET, "/plans/new").authenticated()
                .requestMatchers(HttpMethod.GET, "/", "/plans", "/plans/*").permitAll()
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/plans", false)
                .failureUrl("/login?error")
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/?logout")
                .permitAll());
        return http.build();
    }

    /** Делегуючий кодувальник: нові паролі — BCrypt, підтримує префікси {bcrypt}, {noop}. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /** Публікація подій відмови в доступі (для журналювання). */
    @Bean
    public AuthorizationEventPublisher authorizationEventPublisher(ApplicationEventPublisher publisher) {
        return new SpringAuthorizationEventPublisher(publisher);
    }
}
