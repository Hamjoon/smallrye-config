package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_35_SUTest {

    // Simple ConfigSource that returns a single property
    private static class MapConfigSource implements ConfigSource {
        private final Map<String, String> properties;

        MapConfigSource(Map<String, String> properties) {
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
            return "MapConfigSource";
        }

        @Override
        public int getOrdinal() {
            // High ordinal to make sure it wins over defaults
            return 500;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    // A minimal config‑mapping interface
    public interface TestMapping {
        String value();
    }

    @Test
    public void testWithMapping() {
        // Prepare a config source that supplies the property expected by the mapping
        ConfigSource source = new MapConfigSource(
                Collections.singletonMap("my.value", "expected"));

        // Build the configuration, registering the mapping with an explicit prefix
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(source)
                .withMapping(TestMapping.class, "my")
                .build();

        // Retrieve the mapping implementation from the built config
        TestMapping mapping = config.getConfigMapping(TestMapping.class);

        // Verify that the mapping correctly reads the supplied property
        assertNotNull("Mapping instance should not be null", mapping);
        assertEquals("expected", mapping.value());
    }
}
