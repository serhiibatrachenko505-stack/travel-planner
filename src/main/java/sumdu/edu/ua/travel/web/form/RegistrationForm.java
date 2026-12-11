package sumdu.edu.ua.travel.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Форма реєстрації нового користувача. */
public class RegistrationForm {

    @NotBlank(message = "Вкажіть логін")
    @Size(min = 3, max = 50, message = "Логін від 3 до 50 символів")
    @Pattern(regexp = "[A-Za-z0-9_.-]*", message = "Лише латинські літери, цифри та символи _ . -")
    private String username;

    @NotBlank(message = "Вкажіть електронну пошту")
    @Email(message = "Некоректна адреса електронної пошти")
    @Size(max = 120, message = "Адреса не довша за 120 символів")
    private String email;

    @NotBlank(message = "Вкажіть пароль")
    @Size(min = 6, max = 100, message = "Пароль від 6 до 100 символів")
    private String password;

    @NotBlank(message = "Повторіть пароль")
    private String confirmPassword;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
