package com.hcltraining;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Older clients may omit ISBN. A supplied blank string is invalid.
        if (value == null) {
            return true;
        }
        if (value.length() > 25 || !value.matches("[0-9]+(?:[- ][0-9]+)*(?:[- ]?X)?")) {
            return false;
        }
        String digits = value.replace("-", "").replace(" ", "");
        int sum = 0;
        if (digits.matches("[0-9]{9}[0-9X]") && !digits.equals("0000000000")) {
            // The last ISBN-10 digit can be X, representing ten.
            for (int i = 0; i < 10; i++) {
                char digit = digits.charAt(i);
                sum += (10 - i) * (digit == 'X' ? 10 : digit - '0');
            }
            return sum % 11 == 0;
        }
        if (digits.matches("97[89][0-9]{10}")) {
            // ISBN-13 alternates weights 1 and 3, including the check digit.
            for (int i = 0; i < 13; i++) {
                sum += (digits.charAt(i) - '0') * (i % 2 == 0 ? 1 : 3);
            }
            return sum % 10 == 0;
        }
        return false;
    }
}
