package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the {@link ConfigurableConfigSource#getProperties()} contract.
 * The test verifies that the returned map is the live backing map of the
 * {@link ConfigurableConfigSource} implementation – modifications to the map
 * are reflected in subsequent calls to {@code getProperties()}.
 */
public class ConfigurableConfigSource_getProperties_1_SUTest {

    /**
     * Simple in‑memory implementation of {@link ConfigurableConfigSource}
     * used only for this test.
     */
    private static final class SimpleConfigSource implements ConfigurableConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> backing = new HashMap<>();

        SimpleConfigSource(String name, int ordinal, Map<String, String> initial) {
            this.name = name;
            this.ordinal = ordinal;
            if (initial != null) {
                this.backing.putAll(initial);
            }
        }

        @Override
        public Map<String, String> getProperties() {
            return backing;
        }

        @Override
        public String getValue(String key) {
            return backing.get(key);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public boolean isScannable() {
            return true;
        }
    }

    @Test
    public void testGetProperties() {
        // arrange – create a source with a single entry
        Map<String, String> initial = new HashMap<>();
        initial.put("alpha", "A");
        SimpleConfigSource source = new SimpleConfigSource("test-source", 100, initial);

        // act – obtain the live properties map
        Map<String, String> props = source.getProperties();

        // assert – the map contains the initial entry
        assertEquals("A", props.get("alpha"));
        assertEquals(1, props.size());

        // act – add a new entry via the returned map
        props.put("beta", "B");

        // assert – the source now reflects the added entry
        Map<String, String> afterAdd = source.getProperties();
        assertEquals("B", afterAdd.get("beta"));
        assertEquals(2, afterAdd.size());

        // act – remove an entry via the returned map
        props.remove("alpha");

        // assert – the removal is visible on subsequent calls
        Map<String, String> afterRemove = source.getProperties();
        assertNull(afterRemove.get("alpha"));
        assertEquals(1, afterRemove.size());
        assertTrue(afterRemove.containsKey("beta"));
    }
}
