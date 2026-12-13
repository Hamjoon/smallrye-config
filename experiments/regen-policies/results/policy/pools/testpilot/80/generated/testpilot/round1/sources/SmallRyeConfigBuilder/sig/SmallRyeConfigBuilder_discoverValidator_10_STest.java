package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverValidator_10_STest {

    @Test
    public void testDiscoverValidator() {
        // The builder should attempt to discover a ConfigValidator via ServiceLoader.
        // In the test environment we have not provided any implementation, so the result must be null.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConfigValidator validator = builder.discoverValidator();
        assertNull("No ConfigValidator should be discovered when none is present", validator);
    }
}
