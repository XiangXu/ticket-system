package com.example.tickets.ticket;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

/**
 * Required text. Replaces {@code @NotBlank} plus {@code @Size}: the former accepts full-width and
 * non-breaking spaces, and the latter counts UTF-16 units, while the contract's maxLength counts Unicode code points.
 *
 * <p>This limit does not guarantee that the text fits its column: VARCHAR2 also has a byte limit
 * (4000 by default), even with CHAR semantics. The column must have room for {@code max} characters
 * of up to 4 bytes each, or be a CLOB.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = RequiredText.Validator.class)
public @interface RequiredText {

    int max();

    String message() default "must not be blank and must be at most {max} characters";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<RequiredText, String> {

        private int max;

        @Override
        public void initialize(RequiredText constraint) {
            max = constraint.max();
        }

        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            return value != null && !isBlank(value) && value.codePointCount(0, value.length()) <= max;
        }

        /** Checks both because isWhitespace excludes non-breaking spaces and isSpaceChar excludes tabs and newlines. */
        private static boolean isBlank(String value) {
            return value.codePoints().allMatch(c -> Character.isWhitespace(c) || Character.isSpaceChar(c));
        }
    }
}
