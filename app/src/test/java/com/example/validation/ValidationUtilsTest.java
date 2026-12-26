package com.example.validation;

import org.junit.Test;
import static org.junit.Assert.*;

public class ValidationUtilsTest {

    @Test
    public void testValidateRequired() {
        assertTrue(ValidationUtils.validateRequired("John Doe", "Name").isValid());
        assertFalse(ValidationUtils.validateRequired("", "Name").isValid());
        assertFalse(ValidationUtils.validateRequired("   ", "Name").isValid());
        assertFalse(ValidationUtils.validateRequired(null, "Name").isValid());
    }

    @Test
    public void testValidateDriverAge() {
        // Valid
        assertTrue(ValidationUtils.validateDriverAge("18").isValid());
        assertTrue(ValidationUtils.validateDriverAge("35").isValid());
        assertTrue(ValidationUtils.validateDriverAge("80").isValid());

        // Invalid
        assertFalse(ValidationUtils.validateDriverAge("17").isValid());
        assertFalse(ValidationUtils.validateDriverAge("0").isValid());
        assertFalse(ValidationUtils.validateDriverAge("-5").isValid());
        assertFalse(ValidationUtils.validateDriverAge("81").isValid());
        assertFalse(ValidationUtils.validateDriverAge("abc").isValid());
        assertFalse(ValidationUtils.validateDriverAge("").isValid());
    }

    @Test
    public void testValidateOwnerAge() {
        // Optional: empty is valid
        assertTrue(ValidationUtils.validateOwnerAge("").isValid());
        assertTrue(ValidationUtils.validateOwnerAge(null).isValid());

        // Valid
        assertTrue(ValidationUtils.validateOwnerAge("18").isValid());
        assertTrue(ValidationUtils.validateOwnerAge("50").isValid());
        assertTrue(ValidationUtils.validateOwnerAge("120").isValid());

        // Invalid
        assertFalse(ValidationUtils.validateOwnerAge("17").isValid());
        assertFalse(ValidationUtils.validateOwnerAge("121").isValid());
        assertFalse(ValidationUtils.validateOwnerAge("-1").isValid());
        assertFalse(ValidationUtils.validateOwnerAge("xyz").isValid());
    }

    @Test
    public void testValidateExperience() {
        // Zero is valid
        assertTrue(ValidationUtils.validateExperience("0", "25").isValid());
        assertTrue(ValidationUtils.validateExperience("5", "25").isValid());

        // Negative is invalid
        assertFalse(ValidationUtils.validateExperience("-1", "25").isValid());
        // Experience exceeding driving age (e.g. 20 years exp at age 20)
        assertFalse(ValidationUtils.validateExperience("20", "20").isValid());
        // Non-numeric
        assertFalse(ValidationUtils.validateExperience("five", "25").isValid());
    }

    @Test
    public void testValidatePhone() {
        // Valid phone formats (preserve leading 0s and prefixes, >= 7 digits)
        assertTrue(ValidationUtils.validatePhone("+1 555-0199").isValid());
        assertTrue(ValidationUtils.validatePhone("0712345678").isValid());
        assertTrue(ValidationUtils.validatePhone("+44 (0) 20 7946 0991").isValid());

        // Invalid: too short or bad chars
        assertFalse(ValidationUtils.validatePhone("12345").isValid());
        assertFalse(ValidationUtils.validatePhone("").isValid());
        assertFalse(ValidationUtils.validatePhone("phone#123").isValid());
    }

    @Test
    public void testValidateModelYear() {
        assertTrue(ValidationUtils.validateModelYear("2020").isValid());
        assertTrue(ValidationUtils.validateModelYear("1985").isValid());

        // Too old
        assertFalse(ValidationUtils.validateModelYear("1970").isValid());
        // Future impossible
        assertFalse(ValidationUtils.validateModelYear("2099").isValid());
        // Non-numeric
        assertFalse(ValidationUtils.validateModelYear("year").isValid());
    }
}
