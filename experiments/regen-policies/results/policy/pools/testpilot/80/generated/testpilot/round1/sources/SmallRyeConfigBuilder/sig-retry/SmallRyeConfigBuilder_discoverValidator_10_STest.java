package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverValidator_10_STest {

    @Test
    public void testDiscoverValidator() {
        // The builder attempts to discover a ConfigValidator via ServiceLoader.
        // In the test environment we have not provided any implementation, so the builder
        // falls back to its built‑in no‑op validator. Therefore the result must be non‑null.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConfigValidator validator = builder.discoverValidator();

        assertNotNull("A default ConfigValidator should be provided when none is discovered", validator);
        // Optionally verify that the validator is the built‑in no‑op implementation.
        // The built‑in validator is an anonymous class (ConfigValidator$1), so we just
        // ensure it implements the interface and does not throw when invoked.
        try {
            validator.validate(null);
        } catch (Exception e) {
            fail("The default ConfigValidator should not throw an exception when invoked: " + e);
        }
    }
}
