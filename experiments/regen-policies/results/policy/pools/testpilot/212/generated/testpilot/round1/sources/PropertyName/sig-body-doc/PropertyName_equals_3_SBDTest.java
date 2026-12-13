package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_3_SBDTest {

    @Test
    public void testEquals() {
        // Exact match
        assertTrue(PropertyName.equals("my.prop", "my.prop"));

        // Different separators should be considered equal
        assertTrue(PropertyName.equals("my.prop", "my_prop"));
        assertTrue(PropertyName.equals("my.prop", "my-prop"));
        assertTrue(PropertyName.equals("my_prop", "my-prop"));
        assertTrue(PropertyName.equals("my.prop", "my.prop")); // repeat for symmetry

        // Case‑insensitivity
        assertTrue(PropertyName.equals("my.prop", "MY.PROP"));
        assertTrue(PropertyName.equals("MY_PROP", "my-prop"));
        assertTrue(PropertyName.equals("My.Prop", "my_prop"));

        // Mixed separator and case
        assertTrue(PropertyName.equals("my.PROP_name", "MY-PROP.NAME"));
        assertTrue(PropertyName.equals("my.PROP_name", "my-prop.name"));
        assertTrue(PropertyName.equals("my.PROP_name", "my_prop.name"));

        // Negative cases – different logical names
        assertFalse(PropertyName.equals("my.prop", "my.prop2"));
        assertFalse(PropertyName.equals("my.prop", "myprop"));
        assertFalse(PropertyName.equals("my.prop", "my.prop.extra"));
        assertFalse(PropertyName.equals("my.prop", "my-prop_extra"));
        assertFalse(PropertyName.equals("my.prop", "my.prop ")); // trailing space

        // Null handling – both null should be considered equal, one null should be false
        assertTrue(PropertyName.equals(null, null));
        assertFalse(PropertyName.equals(null, "my.prop"));
        assertFalse(PropertyName.equals("my.prop", null));
    }
}
