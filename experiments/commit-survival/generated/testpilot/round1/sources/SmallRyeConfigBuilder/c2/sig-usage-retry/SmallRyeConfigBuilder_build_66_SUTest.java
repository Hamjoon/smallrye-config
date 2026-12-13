package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_build_66_SUTest {

    @Test
    public void testBuild() {
        // A minimal ConfigSource that provides a single property
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.default", "123");
            }

            @Override
            public String getValue(String name) {
                return "my.default".equals(name) ? "123" : null;
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // Ordinal higher than default sources to ensure it is picked up
                return 500;
            }
        };

        // Build the configuration using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)   // add our test source
                .build();

        // Verify that a SmallRyeConfig instance is returned
        assertNotNull("Config should not be null", config);
        assertTrue("Config should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);

        // Verify that the property supplied by the test source is correctly resolved
        int intValue = config.getValue("my.default", int.class);
        assertEquals("The value of 'my.default' should be 123", 123, intValue);
    }
}
