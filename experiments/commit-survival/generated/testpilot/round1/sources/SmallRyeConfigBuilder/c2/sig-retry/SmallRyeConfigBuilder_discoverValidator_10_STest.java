package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverValidator_10_STest {

    @Test
    public void testDiscoverValidator() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // When no ConfigValidator implementation is present, discoverValidator()
        // returns a no‑op validator rather than null.
        ConfigValidator validator = builder.discoverValidator();
        assertNotNull(
                "When no ConfigValidator implementation is present, discoverValidator() should return a no‑op validator",
                validator);

        // The default validator must be a no‑op and must not throw any exception when invoked.
        try {
            validator.validate(builder.build());
        } catch (Exception e) {
            fail("The default ConfigValidator should not throw any exception, but threw: " + e);
        }
    }
}
