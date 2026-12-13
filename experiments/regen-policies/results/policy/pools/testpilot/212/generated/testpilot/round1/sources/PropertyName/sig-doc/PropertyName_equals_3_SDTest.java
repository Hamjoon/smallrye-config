package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_3_SDTest {

    @Test
    public void testEquals() {
        // Positive cases – different separators and case variations should be considered equal
        assertTrue(PropertyName.equals("my.prop", "my.prop"));
        assertTrue(PropertyName.equals("my.prop", "my-prop"));
        assertTrue(PropertyName.equals("my.prop", "my_prop"));
        assertTrue(PropertyName.equals("my.prop", "MY.PROP"));
        assertTrue(PropertyName.equals("my.prop", "my.PROP"));
        assertTrue(PropertyName.equals("my.prop", "MY-prop"));
        assertTrue(PropertyName.equals("my.prop", "MY_prop"));

        // Multiple segments
        assertTrue(PropertyName.equals("a.b.c", "a-b-c"));
        assertTrue(PropertyName.equals("a.b.c", "a_b_c"));
        assertTrue(PropertyName.equals("a.b.c", "A.B.C"));
        assertTrue(PropertyName.equals("a.b.c", "A-B-C"));
        assertTrue(PropertyName.equals("a.b.c", "A_B_C"));

        // Negative cases – different logical names should not be equal
        assertFalse(PropertyName.equals("my.prop", "my.prop2"));
        assertFalse(PropertyName.equals("my.prop", "my.prop.extra"));
        assertFalse(PropertyName.equals("my.prop", "myprop"));
        assertFalse(PropertyName.equals("my.prop", "my-prop-"));
        assertFalse(PropertyName.equals("my.prop", "my..prop"));
        assertFalse(PropertyName.equals("my.prop", "my_prop_extra"));

        // Null handling – any null argument should result in false
        assertFalse(PropertyName.equals(null, "my.prop"));
        assertFalse(PropertyName.equals("my.prop", null));
        assertFalse(PropertyName.equals(null, null));
    }
}
