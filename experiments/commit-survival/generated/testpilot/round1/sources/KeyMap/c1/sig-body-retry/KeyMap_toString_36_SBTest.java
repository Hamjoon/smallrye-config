package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyMap#toString()}.
 */
public class KeyMap_toString_36_SBTest {

    @Test
    public void testToString() {
        // Create a KeyMap and populate it with a few entries
        // KeyMap only takes a single type argument (the value type)
        KeyMap<String> map = new KeyMap<>();
        map.put("alpha", "1");
        map.put("beta", "2");
        map.put("gamma", "3");

        // Obtain the string representation
        String result = map.toString();

        // Basic sanity checks
        assertNotNull("toString() should never return null", result);
        assertFalse("toString() should not be empty", result.isEmpty());

        // The representation should contain each key‑value pair in the form key=value
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha=1"),
                Matchers.containsString("beta=2"),
                Matchers.containsString("gamma=3")
        ));

        // The result should start with a '{' and end with a '}' (the typical Map format)
        assertTrue("Result should start with '{'", result.trim().startsWith("{"));
        assertTrue("Result should end with '}'", result.trim().endsWith("}"));
    }
}
