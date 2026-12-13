package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

/**
 * Tests that {@link SmallRyeConfigBuilder#build()} creates a usable {@link SmallRyeConfig}
 * instance and that values supplied via a custom {@link ConfigSource} are correctly
 * resolved.
 */
public class SmallRyeConfigBuilder_build_71_SBUTest {

    @Test
    public void testBuild() {
        // Prepare a simple ConfigSource that provides a single property
        final Map<String, String> props = new HashMap<>();
        props.put("my.prop", "123");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // Ensure it is consulted before default sources
                return 500;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }
        };

        // Build the configuration using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(testSource)
                .build();

        // Verify that a SmallRyeConfig instance is returned
        assertNotNull("Config should not be null", config);
        assertTrue("Config should be instance of SmallRyeConfig", config instanceof SmallRyeConfig);

        // Verify that the property supplied by the custom source is resolved correctly
        int value = config.getValue("my.prop", int.class);
        assertEquals("The value of 'my.prop' should be 123", 123, value);
    }
}
