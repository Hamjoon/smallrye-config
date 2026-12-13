package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.Config;
import io.smallrye.config.WithDefault;   // <-- use SmallRye's WithDefault
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructRoot_1_STest {

    // Simple mapping interface used for the test
    @ConfigMapping(prefix = "test")
    interface TestConfig {
        @WithDefault("default-value")
        String greeting();
    }

    @Test
    public void testConstructRoot() {
        // Build a minimal configuration (no sources, defaults will be used)
        Config config = new SmallRyeConfigBuilder().build();

        // Create the mapping context for the given Config instance
        ConfigMappingContext context = ConfigMappingContext.builder()
                .withConfig(config)
                .build();

        // Construct the root mapping implementation
        TestConfig root = context.constructRoot(TestConfig.class);

        // Verify that the implementation respects the @WithDefault value
        assertNotNull("Root mapping must not be null", root);
        assertEquals("default-value", root.greeting());

        // Verify that calling constructRoot again returns a new (or cached) instance
        TestConfig secondRoot = context.constructRoot(TestConfig.class);
        assertNotNull(secondRoot);
        assertEquals("default-value", secondRoot.greeting());
        // The two instances are expected to be of the same generated type (they may be the same instance)
        assertEquals(root.getClass(), secondRoot.getClass());
    }
}
