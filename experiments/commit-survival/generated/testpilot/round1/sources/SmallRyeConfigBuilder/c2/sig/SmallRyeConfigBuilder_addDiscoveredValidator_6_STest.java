package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredValidator_6_STest {

    @Test
    public void testAddDiscoveredValidator() {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The method should return the same builder instance (fluent API)
        SmallRyeConfigBuilder returned = builder.addDiscoveredValidator();
        assertSame("addDiscoveredValidator must return the same builder instance", builder, returned);

        // Building the configuration must succeed and produce a non‑null config
        SmallRyeConfig config = builder.build();
        assertNotNull("Config built after addDiscoveredValidator must not be null", config);

        // With no discovered validators on the test classpath, validation should be a no‑op
        // and must not throw any exception.
        try {
            config.validate();
        } catch (Exception e) {
            fail("Validation should not throw when no validators are discovered: " + e);
        }
    }
}
