package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_33_STest {

    @ConfigMapping(prefix = "my.prefix")
    public interface MyConfig {
        String name();

        int count();
    }

    /**
     * Simple {@link ConfigSource} implementation backed by a {@link Map}.
     */
    private static class SimpleMapConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleMapConfigSource(String name, Map<String, String> properties, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = new HashMap<>(properties);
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
            return ordinal;
        }
    }

    @Test
    public void testGetConfigMapping() {
        // Prepare a map‑based config source with the expected properties
        Map<String, String> values = new HashMap<>();
        values.put("my.prefix.name", "test");
        values.put("my.prefix.count", "5");

        // Build a SmallRyeConfig instance that uses the map source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(new SimpleMapConfigSource("test-source", values, 100))
                .build();

        // Retrieve the config mapping using the explicit prefix argument
        MyConfig mapping = config.getConfigMapping(MyConfig.class, "my.prefix");

        // Verify that the mapping correctly reflects the underlying configuration
        assertNotNull("Mapping should not be null", mapping);
        assertEquals("test", mapping.name());
        assertEquals(5, mapping.count());
    }
}
