package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_3_STest {

    @Test
    public void testEquals() {
        // Direct equality
        assertTrue(PropertyName.equals("my.prop", "my.prop"));
        // Hyphen vs dot
        assertTrue(PropertyName.equals("my.prop", "my-prop"));
        // Underscore vs dot
        assertTrue(PropertyName.equals("my.prop", "my_prop"));
        // Mixed separators
        assertTrue(PropertyName.equals("my-prop", "my_prop"));
        // Case insensitivity (if supported by PropertyName)
        assertTrue(PropertyName.equals("My.Prop", "my.prop"));
        // Different names
        assertFalse(PropertyName.equals("my.prop", "my.other"));
        // Null handling – should return false rather than throwing
        assertFalse(PropertyName.equals(null, "my.prop"));
        assertFalse(PropertyName.equals("my.prop", null));
        assertFalse(PropertyName.equals(null, null));
    }
}
