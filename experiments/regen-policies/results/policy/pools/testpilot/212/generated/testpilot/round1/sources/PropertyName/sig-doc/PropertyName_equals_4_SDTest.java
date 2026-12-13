package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_4_SDTest {

    @Test
    public void testEquals() {
        // Simple equality with different case and separator styles
        assertTrue(PropertyName.equals(
                "my.prop-name", 0, "my.prop-name".length(),
                "MY_PROP.NAME", 0, "MY_PROP.NAME".length()));

        // Equality when only a sub‑region of the first string is compared
        String name = "prefix.my.prop-name.suffix";
        int offset = "prefix.".length();                     // start of "my.prop-name"
        int len = "my.prop-name".length();                  // length of the sub‑region
        assertTrue(PropertyName.equals(
                name, offset, len,
                "MY_PROP.NAME", 0, "MY_PROP.NAME".length()));

        // Different content – should be false
        assertFalse(PropertyName.equals(
                "my.prop-name", 0, "my.prop-name".length(),
                "my.prop.other", 0, "my.prop.other".length()));

        // Different content when using a sub‑region – should be false
        assertFalse(PropertyName.equals(
                name, offset, len,
                "my.prop.other", 0, "my.prop.other".length()));

        // Mixed separators (dot, underscore, hyphen) and case – should be true
        assertTrue(PropertyName.equals(
                "a_b.c-d", 0, "a_b.c-d".length(),
                "A-B_C.D", 0, "A-B_C.D".length()));
    }
}
