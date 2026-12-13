package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigMappingContext#getProblems()}.
 */
public class ConfigMappingContext_getProblems_8_STest {

    @Test
    public void testGetProblems() {
        // Build a fresh ConfigMappingContext – it should contain no validation problems.
        Config config = ConfigProvider.getConfig();
        ConfigMappingContext context = ConfigMappingContext.of(config);

        // The problems list must never be {@code null}.
        List<ConfigValidationException.Problem> problems = context.getProblems();
        assertNotNull("Problems list should not be null", problems);

        // With a newly created context and no validation performed, the list must be empty.
        assertTrue("Problems list should be empty for a fresh context", problems.isEmpty());

        // For completeness, verify that the list is immutable – attempts to modify it should fail.
        try {
            problems.add(new ConfigValidationException.Problem("dummy message", "dummy location"));
            fail("Problems list should be immutable and not allow addition");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
