package com.artur_sres.multinova.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.nio.charset.StandardCharsets;

public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value != null && value.length() >= 8
                && value.getBytes(StandardCharsets.UTF_8).length <= 72
                && value.codePoints().anyMatch(Character::isLetter)
                && value.chars().anyMatch(c -> c >= '0' && c <= '9');
    }
}
