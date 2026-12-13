package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.StreamSupport;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSources_22_STest {

    @Test
    public void testWithSources() {
        // Create a simple ConfigSource that provides a single property
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.test.prop", "myValue");
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            // Use a high ordinal so it wins over any default sources
            @Override
            public int getOrdinal() {
                return 500;
            }

            // Required by ConfigSource in newer MP Config versions
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the configuration with the custom source
        List<ConfigSource> sources = Arrays.asList(testSource);
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(sources)
                .build();

        // Verify that the property from the custom source is available
        assertEquals("myValue", config.getValue("my.test.prop", String.class));

        // Verify that the custom source is part of the resulting config sources
        boolean sourceFound = StreamSupport.stream(config.getConfigSources().spliterator(), false)
                .anyMatch(cs -> cs.getName().equals("testSource"));
        assertTrue("Custom ConfigSource should be present in the built config", sourceFound);
    }
}
