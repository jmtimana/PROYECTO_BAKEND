package com.skillmatch.util;

import com.skillmatch.exception.ValidationException;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PasswordValidator {

    public void validate(String password) {
        if (password == null || password.length() < 8) {
            throw new ValidationException("La contraseña debe tener mínimo 8 caracteres");
        }
        if (!password.matches(".*[A-Z].*")) {
            throw new ValidationException("La contraseña debe contener al menos una mayúscula");
        }
        if (!password.matches(".*[0-9].*")) {
            throw new ValidationException("La contraseña debe contener al menos un número");
        }
    }
}
