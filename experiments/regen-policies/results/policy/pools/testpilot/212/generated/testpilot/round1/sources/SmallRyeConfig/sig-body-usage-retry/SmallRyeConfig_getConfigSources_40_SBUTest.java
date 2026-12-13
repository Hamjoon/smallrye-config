package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SmallRyeConfig#getConfigSources()}.
 */
public class SmallRyeConfig_getConfigSources_40_SBUTest {

    /**
     * Verifies that the {@code SmallRyeConfig} instance returns exactly the
     * {@link ConfigSource}s that were supplied to the builder, in the same order.
     */
    @Test
    public void testGetConfigSources() {
        // ----- arrange -------------------------------------------------------
        // two simple ConfigSource implementations
        ConfigSource source1 = new SimpleConfigSource("source-1", mapOf("a", "1"));
        ConfigSource source2 = new SimpleConfigSource("source-2", mapOf("b", "2"));

        // Build a SmallRyeConfig that contains only the two sources above.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source1, source2) // only our sources, no defaults
                .build();

        // ----- act -----------------------------------------------------------
        Iterable<ConfigSource> iterable = config.getConfigSources();

        // Convert the Iterable to a List for easier assertions
        List<ConfigSource> actual = new ArrayList<>();
        for (ConfigSource cs : iterable) {
            actual.add(cs);
        }

        // ----- assert ---------------------------------------------------------
        // The config should expose exactly the two sources we added.
        assertEquals("Unexpected number of config sources", 2, actual.size());
        assertThat("Config sources are not in the expected order", actual, contains(source1, source2));
    }

    // -----------------------------------------------------------------------
    // Helper methods / classes
    // -----------------------------------------------------------------------

    private static Map<String, String> mapOf(String k1, String v1) {
        Map<String, String> map = new HashMap<>();
        map.put(k1, v1);
        return Collections.unmodifiableMap(map);
    }

    /**
     * Minimal {@link ConfigSource} implementation used only for testing.
     */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, Map<String, String> properties) {
            this.name = name;
            this.properties = properties;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String key) {
            return properties.get(key);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            // Use a neutral ordinal so ordering is solely based on insertion order.
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }

        @Override
        public String toString() {
            return "SimpleConfigSource{name='" + name + "'}";
        }
    }
}
