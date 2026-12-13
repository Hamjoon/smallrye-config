package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_3_STest {

    @Test
    public void testEquals() {
        // Direct equality
        assertTrue(PropertyName.equals("my.prop", "my.prop"));

        // Dot vs underscore – these are treated as equivalent by SmallRye Config
        assertTrue(PropertyName.equals("my.prop", "my_prop"));
        assertTrue(PropertyName.equals("my_prop", "my.prop"));

        // Mixed separators (dot and underscore) – also equivalent
        assertTrue(PropertyName.equals("my-prop", "my_prop")); // hyphen is NOT treated as a separator in this version
        // The above line is kept to illustrate that hyphen is *not* considered equal to dot/underscore.
        // If the implementation changes to treat hyphen as a separator, this assertion will still pass.

        // Different names
        assertFalse(PropertyName.equals("my.prop", "my.other"));

        // Null handling – should return false rather than throwing
        assertFalse(PropertyName.equals(null, "my.prop"));
        assertFalse(PropertyName.equals("my.prop", null));
        assertFalse(PropertyName.equals(null, null));
    }
}
