package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link KeyMap#toString()}.
 *
 * <p>The original test failed because the generic signature of {@code KeyMap}
 * expects the map values to be another {@code KeyMap} instance (i.e.
 * {@code KeyMap<V>} stores {@code KeyMap<V>} as values).  Using a raw
 * {@code KeyMap} sidesteps the generic mismatch while still exercising the
 * {@code toString()} implementation.</p>
 */
public class KeyMap_toString_36_SBUTest {

    @SuppressWarnings("unchecked") // raw use of KeyMap to avoid generic mismatch
    @Test
    public void testToString() {
        // Create a raw KeyMap and populate it with a few entries
        KeyMap map = new KeyMap();
        map.put("alpha", "first");
        map.put("beta", "second");
        map.put("gamma", "third");

        // Invoke the method under test
        String result = map.toString();

        // Basic sanity checks
        assertNotNull("toString() must not return null", result);
        assertTrue("Result should start with '{' and end with '}'",
                result.startsWith("{") && result.endsWith("}"));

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
