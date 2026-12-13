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
        // Arrange: create a KeyMap and populate it with a few entries
        // KeyMap has a single generic type parameter for the value type.
        KeyMap<String> map = new KeyMap<>();
        map.put("first.key", "value1");
        map.put("second.key", "value2");
        map.put("third.key", "value3");

        // Act: obtain the string representation
        String result = map.toString();

        // Assert: the result should contain each entry in the typical map format
        // and be wrapped with curly braces.
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("first.key=value1"),
                Matchers.containsString("second.key=value2"),
                Matchers.containsString("third.key=value3")
        ));

        // Additionally, verify that the number of commas matches the number of entries minus one.
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals("Unexpected number of entries in toString()", 2, commaCount);
    }
}
