package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_3_STest {

    @Test
    public void testEquals() {
        // identical strings
        assertTrue(PropertyName.equals("my.prop", "my.prop"));

        // case‑insensitivity
        assertTrue(PropertyName.equals("my.prop", "MY.PROP"));

        // separator variations
        assertTrue(PropertyName.equals("my.prop", "my-prop"));
        assertTrue(PropertyName.equals("my.prop", "my_prop"));
        assertTrue(PropertyName.equals("my.prop", "MY-PROP"));

        // mixed case and separators
        assertTrue(PropertyName.equals("my.Prop-Name", "MY_PROP_NAME"));

        // different names should be false
        assertFalse(PropertyName.equals("my.prop", "my.other"));
        assertFalse(PropertyName.equals("my.prop", "myprop"));

        // leading/trailing separators are ignored
        assertTrue(PropertyName.equals(".my.prop.", "my.prop"));

        // empty strings
        assertTrue(PropertyName.equals("", ""));
        assertFalse(PropertyName.equals("", "a"));
    }
}
