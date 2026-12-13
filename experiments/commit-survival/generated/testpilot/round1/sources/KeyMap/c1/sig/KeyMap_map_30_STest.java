package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import java.util.function.Function;
import static org.junit.Assert.*;

public class KeyMap_map_30_STest {

    @Test
    public void testMap() {
        // Arrange: create a KeyMap with String values
        KeyMap<String> original = new KeyMap<>();
        original.put("one", "1");
        original.put("two", "2");

        // Act: map the values to Integer using a conversion function
        Function<String, Integer> toInt = Integer::valueOf;
        KeyMap<Integer> mapped = original.map(toInt);

        // Assert: a new KeyMap instance is returned
        assertNotSame("The mapped KeyMap should be a different instance", original, mapped);
        // Assert: the size is preserved
        assertEquals("The size of the mapped KeyMap should match the original", original.size(), mapped.size());
        // Assert: each value is correctly transformed
        assertEquals(Integer.valueOf(1), mapped.get("one"));
        assertEquals(Integer.valueOf(2), mapped.get("two"));
        // Assert: the original map remains unchanged
        assertEquals("1", original.get("one"));
        assertEquals("2", original.get("two"));
    }
}
