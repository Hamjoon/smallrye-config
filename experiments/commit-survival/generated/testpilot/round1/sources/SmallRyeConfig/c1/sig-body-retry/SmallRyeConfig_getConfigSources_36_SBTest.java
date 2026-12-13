package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getConfigSources_36_SBTest {

    @Test
    public void testGetConfigSources() {
        // Prepare a simple map‑backed ConfigSource
        Map<String, String> data = new HashMap<>();
        data.put("my.prop", "myValue");
        ConfigSource mapSource = new MapConfigSource(data, "test-map-source");

        // Build a SmallRyeConfig that contains the above source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)          // <-- use the correct builder method
                .build();

        // Retrieve the config sources via the method under test
        Iterable<ConfigSource> sources = config.getConfigSources();

        // Verify that the iterable contains exactly the source we added, in the same order
        assertThat(sources, iterableWithSize(1));
        assertThat(sources, contains(mapSource));
    }

    // Simple Map‑based ConfigSource implementation used for the test.
    // SmallRye already provides one, but we re‑declare it here to avoid any
    // hidden dependencies on package‑private classes.
    static class MapConfigSource implements ConfigSource {
        private final Map<String, String> properties;
        private final String name;

        MapConfigSource(Map<String, String> properties, String name) {
            this.properties = Collections.unmodifiableMap(new HashMap<>(properties));
            this.name = name;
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

        @Override
        public int getOrdinal() {
            // Default ordinal for map sources
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }
}
