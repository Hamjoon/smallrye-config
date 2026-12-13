package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_34_SBTest {

    @ConfigMapping(prefix = "my")
    public static interface MyMapping {
        String name();
    }

    /**
     * A very small {@link ConfigSource} implementation that simply returns the supplied map.
     */
    private static class SimpleMapConfigSource implements ConfigSource {
        private final Map<String, String> properties;
        private final String name;

        SimpleMapConfigSource(Map<String, String> properties, String name) {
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
            // Use a high ordinal so it overrides any default sources
            return 500;
        }
    }

    @Test
    public void testWithMapping() {
        // Prepare a simple map‑based config source with a property that matches the mapping prefix
        Map<String, String> values = new HashMap<>();
        values.put("my.name", "test-value");

        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(new SimpleMapConfigSource(values, "test-source"))
                .withMapping(MyMapping.class); // the method under test

        SmallRyeConfig config = builder.build();

        // Retrieve the mapping instance from the built config
        MyMapping mapping = config.getConfigMapping(MyMapping.class);
        assertNotNull("Mapping instance should not be null", mapping);
        assertEquals("The mapped property should be resolved correctly",
                "test-value", mapping.name());
    }
}
