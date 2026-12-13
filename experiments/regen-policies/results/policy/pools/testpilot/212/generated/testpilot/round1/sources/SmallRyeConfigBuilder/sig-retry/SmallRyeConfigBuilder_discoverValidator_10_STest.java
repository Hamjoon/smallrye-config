package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverValidator_10_STest {

    @Test
    public void testDiscoverValidator() {
        // Create a fresh builder with the default environment – a validator should be discovered
        // (the builder provides a default implementation when none is found via ServiceLoader).
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The discoverValidator method is package‑private, but the test class lives in the same
        // package (io.smallrye.config), so we can invoke it directly.
        ConfigValidator validator = builder.discoverValidator();

        // In a clean test environment there is no external ConfigValidator implementation on the
        // classpath, therefore the builder should fall back to its built‑in default validator.
        assertNotNull("A default ConfigValidator should be discovered when none is provided", validator);
    }
}
