package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyMap#toString()}.
 */
public class KeyMap_toString_36_STest {

    @Test
    public void testToString() {
        // Create a KeyMap and populate it with a few entries
        KeyMap<String, String> map = new KeyMap<>();
        map.put("alpha", "1");
        map.put("beta", "2");
        map.put("gamma", "3");

        // Obtain the string representation
        String result = map.toString();

        // Basic sanity checks
        assertNotNull("toString() should not return null", result);
        assertThat("Result should contain opening brace", result, Matchers.startsWith("{"));
        assertThat("Result should contain closing brace", result, Matchers.endsWith("}"));

        // Verify that each entry appears in the string representation
        assertThat("Result should contain entry alpha=1", result, Matchers.containsString("alpha=1"));
        assertThat("Result should contain entry beta=2", result, Matchers.containsString("beta=2"));
        assertThat("Result should contain entry gamma=3", result, Matchers.containsString("gamma=3"));

        // Ensure that entries are separated by commas (the typical Map format)
        assertThat("Entries should be comma‑separated", result, Matchers.containsString(", "));
    }
}
