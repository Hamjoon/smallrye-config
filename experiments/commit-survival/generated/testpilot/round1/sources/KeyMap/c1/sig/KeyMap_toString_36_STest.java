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
        // Empty map case
        KeyMap emptyMap = new KeyMap();
        String emptyString = emptyMap.toString();
        // Expect a representation that contains empty braces
        assertThat(emptyString, Matchers.anyOf(
                Matchers.is("{}"),
                Matchers.containsString("{}"),
                Matchers.startsWith("KeyMap")
        ));

        // Populated map case
        KeyMap map = new KeyMap();
        map.put("alpha", "1");
        map.put("beta", "2");
        map.put("gamma", "3");

        String result = map.toString();

        // The string should start with the class name (or at least contain it) and include all key‑value pairs.
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("KeyMap"),
                Matchers.containsString("alpha=1"),
                Matchers.containsString("beta=2"),
                Matchers.containsString("gamma=3")
        ));
    }
}
