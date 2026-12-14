package com.artur_sres.multinova.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = PasswordValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPassword {
    String message() default "Use pelo menos 8 caracteres, com letras e números (até 72 bytes).";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
