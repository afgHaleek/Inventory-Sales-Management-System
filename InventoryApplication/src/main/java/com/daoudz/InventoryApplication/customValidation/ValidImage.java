package com.daoudz.InventoryApplication.customValidation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ImageValidator.class)
@Target({ ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidImage {
    String message() default "Please upload a image file (png, jpg, jpeg, max 10MB)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
