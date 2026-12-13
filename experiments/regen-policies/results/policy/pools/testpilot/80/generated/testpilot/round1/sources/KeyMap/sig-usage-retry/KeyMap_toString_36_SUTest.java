package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyMap#toString()}.
 */
public class KeyMap_toString_36_SUTest {

    @Test
    public void testToString() {
        // Arrange: create a KeyMap and populate it with a few entries.
        // KeyMap expects a single type argument (the value type); the key type is always String.
        KeyMap<String> map = new KeyMap<>();
        map.put("first", "1");
        map.put("second", "2");
        map.put("third", "3");

        // Act: obtain the string representation.
        String result = map.toString();

        // Assert: the result should look like a normal map string.
        // It must start with '{', end with '}', and contain each key‑value pair.
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("first=1"),
                Matchers.containsString("second=2"),
                Matchers.containsString("third=3")
        ));

        // Additionally, ensure that the number of commas matches the number of entries minus one.
        // This guards against duplicate or missing entries.
        int expectedCommas = map.size() - 1;
        long actualCommas = result.chars().filter(ch -> ch == ',').count();
        assertEquals("Unexpected number of commas in toString()", expectedCommas, actualCommas);
    }
}
