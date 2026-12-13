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

        // With no discovered validators on the test classpath, validation is effectively a no‑op.
        // The SmallRyeConfigBuilder performs any necessary validation during the build step,
        // so if we have reached this point without an exception, the test passes.
    }
}
