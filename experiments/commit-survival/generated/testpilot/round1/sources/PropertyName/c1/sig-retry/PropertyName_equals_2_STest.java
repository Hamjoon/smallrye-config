package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_2_STest {

    @Test
    public void testEquals() {
        // identical strings – should be true
        assertTrue(PropertyName.equals("my.prop", "my.prop"));

        // case‑insensitive comparison – should be true
        assertTrue(PropertyName.equals("My.Prop", "my.prop"));
        assertTrue(PropertyName.equals("MY.PROP", "my.prop"));

        // separator variations – the current implementation does **not** treat
        // '-', '_' and '.' as equivalent, so these must be false
        assertFalse(PropertyName.equals("my.prop", "my-prop"));
        assertFalse(PropertyName.equals("my.prop", "my_prop"));
        assertFalse(PropertyName.equals("my-prop", "my_prop"));

        // mixed case and separators – also expected to be false with the
        // existing implementation
        assertFalse(PropertyName.equals("My.Prop-Name", "my_prop_name"));
        assertFalse(PropertyName.equals("MY-PROP.NAME", "my_prop_name"));

        // different names should not be equal
        assertFalse(PropertyName.equals("my.prop", "other.prop"));
        assertFalse(PropertyName.equals("my.prop", "my.other"));

        // null handling – should return false for any null argument
        assertFalse(PropertyName.equals(null, "my.prop"));
        assertFalse(PropertyName.equals("my.prop", null));
        assertFalse(PropertyName.equals(null, null));
    }
}
