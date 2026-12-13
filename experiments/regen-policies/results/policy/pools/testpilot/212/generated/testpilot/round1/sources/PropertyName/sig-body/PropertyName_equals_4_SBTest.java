package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_4_SBTest {

    @Test
    public void testEquals() {
        // identical strings, same case
        assertTrue(PropertyName.equals("foo", 0, 3, "foo", 0, 3));

        // identical strings, different case (case‑insensitive)
        assertTrue(PropertyName.equals("FooBar", 0, 7, "foobar", 0, 7));

        // hyphen vs underscore vs dot are considered equivalent
        assertTrue(PropertyName.equals("my.prop", 0, 7, "my-prop", 0, 7));
        assertTrue(PropertyName.equals("my_prop", 0, 7, "my.prop", 0, 7));
        assertTrue(PropertyName.equals("my-prop", 0, 7, "my_prop", 0, 7));

        // mixed offsets / lengths – compare substrings inside larger strings
        String a = "prefix_my.prop_suffix";
        String b = "Xmy-propY";
        // "my.prop" starts at index 7, length 7
        // "my-prop" starts at index 1, length 7
        assertTrue(PropertyName.equals(a, 7, 7, b, 1, 7));

        // different lengths – should be false
        assertFalse(PropertyName.equals("foo", 0, 3, "foobar", 0, 6));

        // same length but different characters after normalization – should be false
        assertFalse(PropertyName.equals("my.prop", 0, 7, "myxprop", 0, 7));

        // offsets that skip characters – ensure only the specified range is compared
        assertTrue(PropertyName.equals("abc_my.prop_xyz", 4, 7, "my-prop", 0, 7));
        assertFalse(PropertyName.equals("abc_my.prop_xyz", 4, 7, "myxprop", 0, 7));
    }
}
