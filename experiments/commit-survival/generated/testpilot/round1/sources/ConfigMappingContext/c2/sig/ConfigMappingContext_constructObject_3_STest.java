package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link ConfigMappingContext#constructObject(String)}.
 */
public class ConfigMappingContext_constructObject_3_STest {

    // Simple config mapping used for the test
    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();
    }

    @Test
    public void testConstructObject() {
        // Build a ConfigMappingContext that knows about MyConfig
        ConfigMappingContext context = ConfigMappingContext.builder()
                .addMapping(MyConfig.class)
                .build();

        // -----------------------------------------------------------------
        // 1) Valid path – should return a non‑null ObjectCreator
        // -----------------------------------------------------------------
        Object creator = context.constructObject("my");
        assertNotNull("ObjectCreator for a known mapping must not be null", creator);

        // -----------------------------------------------------------------
        // 2) Invalid path – must throw ConfigValidationException with a problem
        // -----------------------------------------------------------------
        try {
            context.constructObject("unknown");
            fail("Expected ConfigValidationException for an unknown mapping path");
        } catch (ConfigValidationException e) {
            Set<Problem> problems = e.getProblems();
            assertFalse("Problems set must not be empty", problems.isEmpty());

            boolean containsPath = problems.stream()
                    .anyMatch(p -> p.getMessage().contains("unknown"));
            assertTrue("Exception must contain a problem mentioning the unknown path", containsPath);
        }
    }
}
