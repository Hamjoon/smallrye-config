package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverValidator_10_SBTest {

    @Test
    public void testDiscoverValidator() {
        // Create a builder with the default class loader (no ConfigValidator implementations present)
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the package‑private discoverValidator() method (accessible because the test is in the same package)
        ConfigValidator validator = builder.discoverValidator();

        // The builder should fall back to the EMPTY validator when none are discovered
        assertSame("When no ConfigValidator is available, discoverValidator() must return ConfigValidator.EMPTY",
                ConfigValidator.EMPTY, validator);
    }
}
