package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverValidator_10_STest {

    @Test
    public void testDiscoverValidator() {
        // Create a fresh builder with the default environment – no validator should be discovered.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The discoverValidator method is package‑private, but the test class lives in the same
        // package (io.smallrye.config), so we can invoke it directly.
        ConfigValidator validator = builder.discoverValidator();

        // In a clean test environment there is no ConfigValidator implementation on the classpath,
        // therefore the method should return null.
        assertNull("No ConfigValidator should be discovered by default", validator);
    }
}
