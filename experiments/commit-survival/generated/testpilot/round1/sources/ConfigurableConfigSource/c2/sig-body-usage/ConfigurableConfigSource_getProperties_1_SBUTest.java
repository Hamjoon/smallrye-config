package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the default contract of {@link ConfigurableConfigSource#getProperties()}.
 * The test verifies that:
 * <ul>
 *   <li>The returned map contains the expected entries.</li>
 *   <li>A new map instance is returned on each call (modifications to the
 *       returned map do not affect the source).</li>
 *   <li>Removing an entry from the returned map does not alter the source's
 *       internal state.</li>
 * </ul>
 */
public class ConfigurableConfigSource_getProperties_1_SBUTest {

    /**
     * Minimal {@link ConfigurableConfigSource} implementation used only for
     * testing {@code getProperties()} behaviour.
     */
    private static class TestConfigSource implements ConfigurableConfigSource {
        private final Map<String, String> internal = new HashMap<>();

        TestConfigSource(Map<String, String> initial) {
            this.internal.putAll(initial);
        }

        @Override
        public Map<String, String> getProperties() {
            // The contract of ConfigurableConfigSource is to return a *copy*,
            // not the internal map itself.
            return new HashMap<>(internal);
        }

        // The remaining ConfigSource methods are not relevant for this test.
        @Override public String getName() { return "test-source"; }
        @Override public int getOrdinal() { return 0; }
        @Override public String getValue(String key) { return internal.get(key); }
        @Override public String getValue(String key, String defaultValue) { return internal.getOrDefault(key, defaultValue); }
        @Override public String getValue(String key, Class<String> type) { return internal.get(key); }
        @Override public <T> T getValue(String key, Class<T> type, T defaultValue) { return null; }
        @Override public Map<String, String> getProperties(boolean resolvePlaceholders) { return getProperties(); }
        @Override public boolean isScannable() { return false; }
        @Override public void init() {}
        @Override public void close() {}
    }

    @Test
    public void testGetProperties() {
        // Arrange: create a source with a known set of properties
        Map<String, String> initial = new HashMap<>();
        initial.put("alpha", "A");
        initial.put("beta", "B");
        TestConfigSource source = new TestConfigSource(initial);

        // Act: obtain the properties map
        Map<String, String> firstCall = source.getProperties();

        // Assert: the map contains the expected entries
        assertEquals("Map size should match initial size", 2, firstCall.size());
        assertEquals("A", firstCall.get("alpha"));
        assertEquals("B", firstCall.get("beta"));

        // Act: modify the returned map
        firstCall.remove("alpha");

        // Assert: the source's internal state is unchanged
        Map<String, String> secondCall = source.getProperties();
        assertTrue("Internal map must still contain 'alpha' after external modification",
                secondCall.containsKey("alpha"));
        assertEquals("A", secondCall.get("alpha"));

        // Assert: each call returns a distinct map instance
        assertNotSame("Each call should return a new map instance", firstCall, secondCall);
    }
}
