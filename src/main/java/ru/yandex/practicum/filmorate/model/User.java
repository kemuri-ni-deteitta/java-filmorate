package ru.yandex.practicum.filmorate.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Представляет пользователя сервиса Filmorate.
 */
@Getter
@Setter
public class User {

    private int id;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Pattern(regexp = "\\S+")
    private String login;

    /**
     * Отображаемое имя пользователя.
     * Допускается отсутствие значения.
     */
    private String name;

    @PastOrPresent
    private LocalDate birthday;
}