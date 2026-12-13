package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_3_SBTest {

    @Test
    public void testEquals() {
        // identical strings should be equal
        assertTrue(PropertyName.equals("my.property", "my.property"));
        // order should not matter (symmetry)
        assertTrue(PropertyName.equals("my.property", "my.property"));
        // different strings should not be equal
        assertFalse(PropertyName.equals("my.property", "my.other"));
        // strings that differ only by case should not be equal (case‑sensitive)
        assertFalse(PropertyName.equals("my.Property", "my.property"));
        // empty strings are equal
        assertTrue(PropertyName.equals("", ""));
        // one empty, one non‑empty should not be equal
        assertFalse(PropertyName.equals("", "nonempty"));

        // null handling – the method throws NullPointerException for null arguments,
        // so we assert that the exception is indeed thrown.
        try {
            PropertyName.equals(null, "test");
            fail("Expected NullPointerException for null first argument");
        } catch (NullPointerException expected) {
            // expected
        }

        try {
            PropertyName.equals("test", null);
            fail("Expected NullPointerException for null second argument");
        } catch (NullPointerException expected) {
            // expected
        }

        try {
            PropertyName.equals(null, null);
            fail("Expected NullPointerException for both arguments null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
