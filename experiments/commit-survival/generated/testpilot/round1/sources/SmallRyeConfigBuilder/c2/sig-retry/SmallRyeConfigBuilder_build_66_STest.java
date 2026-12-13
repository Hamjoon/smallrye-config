package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Properties;

public class SmallRyeConfigBuilder_build_66_STest {

    @Test
    public void testBuild() {
        // Prepare a set of properties that the config should expose
        Properties props = new Properties();
        props.setProperty("my.string", "hello");
        props.setProperty("my.int", "123");

        // Build the configuration using a custom PropertiesConfigSource
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSource(props, "test-properties", 100));

        SmallRyeConfig config = builder.build();

        // Verify that the returned object is a SmallRyeConfig instance
        assertNotNull("Config should not be null", config);
        assertTrue("Config should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);

        // Verify that the properties are correctly resolved
        assertEquals("hello", config.getValue("my.string", String.class));
        assertEquals(Integer.valueOf(123), config.getValue("my.int", Integer.class));
    }
}
