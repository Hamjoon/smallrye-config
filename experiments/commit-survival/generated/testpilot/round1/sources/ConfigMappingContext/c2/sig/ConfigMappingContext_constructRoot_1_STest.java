package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.WithDefault;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructRoot_1_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        @WithDefault("hello")
        String greeting();
    }

    // Not a @ConfigMapping – should trigger validation failure
    public interface NotMapping {
        String foo();
    }

    @Test
    public void testConstructRoot() {
        // Obtain the default (empty) MicroProfile Config instance
        Config mpConfig = ConfigProviderResolver.instance().getConfig();

        // Build a ConfigMappingContext that uses the above Config
        ConfigMappingContext context = ConfigMappingContext.builder()
                .withConfig(mpConfig)
                .build();

        // 1️⃣ Successful construction of a valid @ConfigMapping interface
        MyConfig root = context.constructRoot(MyConfig.class);
        assertNotNull("Root proxy must not be null", root);
        assertEquals("Default value from @WithDefault must be returned", "hello", root.greeting());

        // 2️⃣ Attempt to construct a mapping for a type that is NOT annotated with @ConfigMapping
        try {
            context.constructRoot(NotMapping.class);
            fail("Expected ConfigValidationException because NotMapping is not a @ConfigMapping");
        } catch (ConfigValidationException e) {
            // The exception should contain at least one problem describing the missing @ConfigMapping
            assertFalse("Exception must contain at least one problem", e.getProblems().isEmpty());
            // Verify that the problem message mentions the interface name
            boolean mentionsInterface = e.getProblems().stream()
                    .anyMatch(p -> p.getMessage().contains(NotMapping.class.getName()));
            assertTrue("Problem message should mention the non‑mapped interface", mentionsInterface);
        }
    }
}
