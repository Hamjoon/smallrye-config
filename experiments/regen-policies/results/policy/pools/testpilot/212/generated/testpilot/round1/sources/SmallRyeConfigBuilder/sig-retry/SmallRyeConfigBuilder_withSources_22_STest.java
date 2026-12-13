package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSources_22_STest {

    @Test
    public void testWithSources() {
        // Create a simple ConfigSource that provides a single property
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.prop", "myValue");
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // Use a high ordinal so it is definitely taken into account
                return 300;
            }

            // New method required by the current ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build a SmallRyeConfig using the withSources method
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(Collections.singletonList(testSource))
                .build();

        // Verify that the property supplied by the ConfigSource is available
        assertEquals("myValue", config.getValue("my.prop", String.class));

        // Verify that the ConfigSource is present in the config's source list
        boolean sourceFound = false;
        for (ConfigSource cs : config.getConfigSources()) {
            if ("testSource".equals(cs.getName())) {
                sourceFound = true;
                break;
            }
        }
        assertTrue("The test ConfigSource should be present in the config", sourceFound);
    }
}
