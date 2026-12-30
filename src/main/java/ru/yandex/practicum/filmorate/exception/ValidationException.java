package ru.yandex.practicum.filmorate.exception;

/**
 * Сигнализирует о нарушении правил валидации приложения.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}