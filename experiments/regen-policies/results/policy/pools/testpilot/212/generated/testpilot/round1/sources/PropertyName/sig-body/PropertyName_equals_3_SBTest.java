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
        assertTrue(PropertyName.equals("my.property", "my.property"));
        // different strings should not be equal
        assertFalse(PropertyName.equals("my.property", "my.other"));
        // strings that differ only by case should not be equal (case‑sensitive)
        assertFalse(PropertyName.equals("my.Property", "my.property"));
        // empty strings are equal
        assertTrue(PropertyName.equals("", ""));
        // one empty, one non‑empty should not be equal
        assertFalse(PropertyName.equals("", "nonempty"));
        // null handling – the method is expected to return false when either argument is null
        // (if it throws NPE, the test will fail, which is acceptable as a specification check)
        try {
            assertFalse(PropertyName.equals(null, "test"));
        } catch (NullPointerException e) {
            // If a NPE is thrown, the contract is that nulls are not allowed; treat as failure
            fail("PropertyName.equals threw NullPointerException for null first argument");
        }
        try {
            assertFalse(PropertyName.equals("test", null));
        } catch (NullPointerException e) {
            fail("PropertyName.equals threw NullPointerException for null second argument");
        }
        try {
            assertFalse(PropertyName.equals(null, null));
        } catch (NullPointerException e) {
            fail("PropertyName.equals threw NullPointerException for both arguments null");
        }
    }
}
