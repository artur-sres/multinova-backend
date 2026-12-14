package com.artur_sres.multinova.validation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordValidatorTests {
    private final PasswordValidator validator = new PasswordValidator();

    @Test
    void enforcesLengthLettersNumbersAndBcryptByteLimit() {
        assertTrue(validator.isValid("senha123", null));
        assertTrue(validator.isValid("maçã1234", null));
        assertFalse(validator.isValid("12345678", null));
        assertFalse(validator.isValid("somenteletras", null));
        assertFalse(validator.isValid("abc123", null));
        assertFalse(validator.isValid("é".repeat(36) + "1", null));
    }
}
