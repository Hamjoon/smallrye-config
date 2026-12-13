package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyMap_toString_36_SBUTest {

    @Test
    public void testToString() {
        // Create a KeyMap and populate it with a few entries
        KeyMap<String> map = new KeyMap<>();
        map.put("alpha", "first");
        map.put("beta", "second");
        map.put("gamma", "third");

        // Invoke the method under test
        String result = map.toString();

        // Basic sanity checks
        assertNotNull("toString() must not return null", result);
        assertTrue("Result should start with '{' and end with '}'", result.startsWith("{") && result.endsWith("}"));

        // Verify that all key‑value pairs are present in the string representation
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha=first"),
                Matchers.containsString("beta=second"),
                Matchers.containsString("gamma=third")
        ));

        // The representation should contain exactly three entries (commas separate entries)
        // This also guards against accidental duplication or omission.
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals("There should be exactly two commas separating three entries", 2, commaCount);
    }
}
