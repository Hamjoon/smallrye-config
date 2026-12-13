package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyMap#toString()}.
 */
public class KeyMap_toString_36_SBUTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        KeyMap<String, String> emptyMap = new KeyMap<>();
        String emptyString = emptyMap.toString();
        assertThat(emptyString, Matchers.is("{}"));

        // Populate the map with a few entries
        KeyMap<String, String> map = new KeyMap<>();
        map.put("alpha", "1");
        map.put("beta", "2");
        map.put("gamma", "3");

        String result = map.toString();

        // The result should be a non‑null string that starts with '{' and ends with '}'
        assertNotNull(result);
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}")
        ));

        // It should contain each key‑value pair in the standard map format
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha=1"),
                Matchers.containsString("beta=2"),
                Matchers.containsString("gamma=3")
        ));

        // The number of commas should be exactly one less than the number of entries
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals(2, commaCount);
    }
}
