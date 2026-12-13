package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSources_19_SBTest {

    /**
     * Verifies that {@code SmallRyeConfigBuilder#withSources(Collection<ConfigSource>)}
     * correctly adds the supplied {@link ConfigSource}s to the builder and that the
     * resulting {@link SmallRyeConfig} can resolve properties from those sources.
     */
    @Test
    public void testWithSources() {
        // ----- arrange -------------------------------------------------------
        // Create two simple ConfigSource implementations
        ConfigSource source1 = new SimpleConfigSource("source1", mapOf("test.key", "value1"));
        ConfigSource source2 = new SimpleConfigSource("source2", mapOf("another.key", "value2"));

        List<ConfigSource> sources = new ArrayList<>();
        Collections.addAll(sources, source1, source2);

        // Build a configuration that only contains the supplied sources.
        // Default and discovered sources are *not* added because we simply
        // omit the corresponding builder calls.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(sources)               // <-- method under test
                .build();

        // ----- act & assert --------------------------------------------------
        // Verify that values from both sources are visible
        assertEquals("value1", config.getValue("test.key", String.class));
        assertEquals("value2", config.getValue("another.key", String.class));

        // Verify that a non‑existent key returns an empty Optional
        assertFalse(config.getOptionalValue("missing.key", String.class).isPresent());
    }

    // -----------------------------------------------------------------------
    // Helper methods / classes
    // -----------------------------------------------------------------------

    /**
     * Creates an immutable map from the supplied key/value pair.
     */
    private static Map<String, String> mapOf(String key, String value) {
        Map<String, String> map = new HashMap<>();
        map.put(key, value);
        return Collections.unmodifiableMap(map);
    }

    /**
     * Very small {@link ConfigSource} implementation used only for testing.
     */
    private static final class SimpleConfigSource implements ConfigSource {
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
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        /**
         * Return a high ordinal to make sure the source is consulted before any
         * default source (which we have not added). The exact value is not
         * important for this test.
         */
        @Override
        public int getOrdinal() {
            return 100;
        }

        /**
         * Required by {@link ConfigSource} in recent versions of the MicroProfile Config API.
         */
        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }
}
