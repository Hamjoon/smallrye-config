package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.WithDefault;               // <-- fixed import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingContext#constructRoot(Class)}.
 */
public class ConfigMappingContext_constructRoot_1_SBTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();                     // required
        @WithDefault("42")
        int number();                      // has a default
    }

    @Test
    public void testConstructRoot() {
        // -----------------------------------------------------------------
        // 1. Happy path – all required properties are present
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withDefaultValue("my.name", "test")
                .withDefaultValue("my.number", "7")
                .build();

        ConfigMappingContext context = ConfigMappingContext.builder()
                .withConfig(config)
                .build();

        MyConfig root = context.constructRoot(MyConfig.class);
        assertEquals("test", root.name());
        assertEquals(7, root.number());

        // -----------------------------------------------------------------
        // 2. Validation – a required property is missing, expect exception
        // -----------------------------------------------------------------
        SmallRyeConfig configMissing = new SmallRyeConfigBuilder()
                .withDefaultValue("my.number", "5") // only the optional property
                .build();

        ConfigMappingContext missingContext = ConfigMappingContext.builder()
                .withConfig(configMissing)
                .build();

        try {
            missingContext.constructRoot(MyConfig.class);
            fail("Expected ConfigValidationException because required property 'my.name' is missing");
        } catch (ConfigValidationException e) {
            // The exception message should mention the missing property name
            assertTrue("Exception message should contain the missing property name",
                    e.getMessage().contains("my.name"));
            // Optionally, verify that the problem set is not empty
            assertFalse(e.getProblems().isEmpty());
        }
    }
}
