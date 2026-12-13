package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.PropertiesConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Properties;

/**
 * Tests the {@link SmallRyeConfigBuilder#build()} method.
 */
public class SmallRyeConfigBuilder_build_66_SBUTest {

    @Test
    public void testBuild() {
        // Prepare a simple property source
        Properties props = new Properties();
        props.setProperty("my.default", "42");

        // Build the configuration using the property source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSourceProvider(props))
                .build();

        // Verify that the returned object is a SmallRyeConfig instance
        assertNotNull("Config should not be null", config);
        assertTrue("Config should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);

        // Verify that the property can be read and correctly converted to an int
        int value = config.getValue("my.default", int.class);
        assertEquals("The value of 'my.default' should be 42", 42, value);
    }
}
