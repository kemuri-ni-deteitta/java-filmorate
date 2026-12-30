package ru.yandex.practicum.filmorate.model;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверяет ограничения Bean Validation модели {@link User},
 * включая формат электронной почты, логина и допустимость даты рождения.
 */
class UserValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    private User user;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @BeforeEach
    void setUp() {
        user = new User();
        user.setEmail("ivan@example.com");
        user.setLogin("ivan_1");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "ivan.example.com"})
    void shouldRejectInvalidEmail(String email) {
        user.setEmail(email);

        assertThat(validator.validate(user)).extracting(violation -> violation.getPropertyPath().toString()).containsOnly("email");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", " ivan", "ivan ", "ivan petrov", "ivan\tpetrov", "ivan\npetrov"})
    void shouldRejectInvalidLogin(String login) {
        user.setLogin(login);

        assertThat(validator.validate(user)).extracting(violation -> violation.getPropertyPath().toString()).containsOnly("login");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "Иван Петров"})
    void shouldAcceptOptionalName(String name) {
        user.setName(name);

        assertThat(validator.validate(user)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void shouldAcceptPastOrPresentBirthday(int daysOffset) {
        user.setBirthday(LocalDate.now().plusDays(daysOffset));

        assertThat(validator.validate(user)).isEmpty();
    }

    @Test
    void shouldAcceptValidUserWithoutIdNameAndBirthday() {
        assertThat(validator.validate(user)).isEmpty();
    }


    @Test
    void shouldRejectFutureBirthday() {
        user.setBirthday(LocalDate.now().plusDays(1));

        assertThat(validator.validate(user)).extracting(violation -> violation.getPropertyPath().toString()).containsOnly("birthday");
    }


}