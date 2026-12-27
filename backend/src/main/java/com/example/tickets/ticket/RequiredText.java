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
 * 必填文本。不用 {@code @NotBlank} 加 {@code @Size}，因为前者放过全角空格和不间断空格，
 * 后者按 UTF-16 计数，而契约的 maxLength 和 Oracle 的 CHAR 语义都按 Unicode 码点计数。
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = RequiredText.Validator.class)
public @interface RequiredText {

    int max();

    String message() default "不能为空或只有空白，且不能超过 {max} 个字符";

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

        /** isWhitespace 不含不间断空格，isSpaceChar 不含制表符和换行，所以两个都要查。 */
        private static boolean isBlank(String value) {
            return value.codePoints().allMatch(c -> Character.isWhitespace(c) || Character.isSpaceChar(c));
        }
    }
}
