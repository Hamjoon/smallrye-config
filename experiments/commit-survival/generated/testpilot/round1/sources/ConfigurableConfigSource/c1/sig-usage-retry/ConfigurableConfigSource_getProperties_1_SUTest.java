package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/**
 * Tests for {@link ConfigurableConfigSource#getProperties()}.
 */
public class ConfigurableConfigSource_getProperties_1_SUTest {

    /**
     * Verifies that {@code getProperties()} returns a mutable map that reflects
     * changes made to it and that subsequent calls return the same map instance.
     */
    @Test
    public void testGetProperties() {
        // arrange – create a simple configurable config source with two entries
        Map<String, String> initial = new HashMap<>();
        initial.put("key1", "value1");
        initial.put("key2", "value2");
        SimpleConfigSource configSource = new SimpleConfigSource("test-source", initial);

        // act – obtain the properties map
        Map<String, String> propsFirst = configSource.getProperties();

        // assert – the map contains the initial entries
        assertEquals(2, propsFirst.size());
        assertEquals("value1", propsFirst.get("key1"));
        assertEquals("value2", propsFirst.get("key2"));

        // act – modify the map returned by getProperties()
        propsFirst.remove("key1");
        propsFirst.put("key3", "value3");

        // assert – the modifications are reflected in a subsequent call
        Map<String, String> propsSecond = configSource.getProperties();
        assertEquals(2, propsSecond.size());
        assertNull(propsSecond.get("key1"));
        assertEquals("value2", propsSecond.get("key2"));
        assertEquals("value3", propsSecond.get("key3"));

        // assert – the same map instance is returned each time
        assertSame(propsFirst, propsSecond);
    }

    /**
     * A minimal in‑memory implementation of {@link ConfigurableConfigSource}
     * used solely for the purpose of this test.
     */
    private static class SimpleConfigSource extends ConfigurableConfigSource {
        SimpleConfigSource(String name, Map<String, String> initialData) {
            // ConfigurableConfigSource provides a constructor that accepts the
            // source name and a mutable map of properties.
            super(name, new HashMap<>(initialData));
        }

        // The default ordinal of ConfigurableConfigSource is 0, but we keep the
        // explicit override for clarity.
        @Override
        public int getOrdinal() {
            return 0;
        }
    }
}
