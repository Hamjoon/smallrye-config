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
    private static class SimpleConfigSource implements ConfigurableConfigSource {
        private final String name;
        private final Map<String, String> data;

        SimpleConfigSource(String name, Map<String, String> initialData) {
            this.name = name;
            // keep a mutable copy so the source can be changed via the map
            this.data = new HashMap<>(initialData);
        }

        @Override
        public Map<String, String> getProperties() {
            // return the mutable backing map directly
            return data;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            // default ordinal for a test source
            return 0;
        }

        @Override
        public String getValue(String propertyName) {
            return data.get(propertyName);
        }

        @Override
        public Set<String> getPropertyNames() {
            return data.keySet();
        }
    }
}
