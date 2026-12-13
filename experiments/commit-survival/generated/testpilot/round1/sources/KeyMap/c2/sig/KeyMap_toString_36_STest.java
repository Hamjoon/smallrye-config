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
        // Arrange: create a KeyMap and populate it with a few entries.
        KeyMap map = new KeyMap();
        map.put("alpha", "1");
        map.put("beta", "2");
        map.put("gamma", "3");

        // Act: obtain the string representation.
        String result = map.toString();

        // Assert: the result should contain the class name and all key‑value pairs.
        // The exact format of KeyMap#toString() is not part of the public contract,
        // therefore we only verify that the essential information is present.
        assertThat("toString should contain the class name",
                result, Matchers.containsString("KeyMap"));
        assertThat("toString should contain the entry alpha=1",
                result, Matchers.containsString("alpha=1"));
        assertThat("toString should contain the entry beta=2",
                result, Matchers.containsString("beta=2"));
        assertThat("toString should contain the entry gamma=3",
                result, Matchers.containsString("gamma=3"));
        // Additionally, ensure that the string looks like a map representation (has braces).
        assertThat("toString should contain opening brace",
                result, Matchers.containsString("{"));
        assertThat("toString should contain closing brace",
                result, Matchers.containsString("}"));
    }
}
