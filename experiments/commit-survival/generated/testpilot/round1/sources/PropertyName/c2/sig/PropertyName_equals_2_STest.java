package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_2_STest {

    @Test
    public void testEquals() {
        // Positive cases – different separators and case variations should be considered equal
        assertTrue(PropertyName.equals("my.prop", "my.prop"));
        assertTrue(PropertyName.equals("my.prop", "my-prop"));
        assertTrue(PropertyName.equals("my.prop", "my_prop"));
        assertTrue(PropertyName.equals("my-prop", "my_prop"));
        assertTrue(PropertyName.equals("my.prop", "MY.PROP"));
        assertTrue(PropertyName.equals("my-prop", "MY_PROP"));
        assertTrue(PropertyName.equals("my_prop", "MY-PROP"));

        // Negative cases – different logical names should not be equal
        assertFalse(PropertyName.equals("my.prop", "my.prop2"));
        assertFalse(PropertyName.equals("my.prop", "myprop"));
        assertFalse(PropertyName.equals("my.prop", "my.prop.extra"));
        assertFalse(PropertyName.equals("my.prop", "my-prop-"));
        assertFalse(PropertyName.equals("my.prop", null));
        assertFalse(PropertyName.equals(null, "my.prop"));
        // Both null – according to the implementation this should be false (not equal)
        assertFalse(PropertyName.equals(null, null));
    }
}
