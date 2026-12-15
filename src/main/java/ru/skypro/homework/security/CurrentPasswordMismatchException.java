package ru.skypro.homework.security;

import org.springframework.security.authentication.BadCredentialsException;

public class CurrentPasswordMismatchException extends BadCredentialsException {

    public CurrentPasswordMismatchException() {
        super("Неверный текущий пароль");
    }
}
