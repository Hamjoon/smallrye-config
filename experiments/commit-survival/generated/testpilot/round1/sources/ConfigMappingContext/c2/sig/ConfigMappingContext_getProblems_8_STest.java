package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link ConfigMappingContext#getProblems()}.
 */
public class ConfigMappingContext_getProblems_8_STest {

    @Test
    public void testGetProblems() {
        // Build a fresh ConfigMappingContext – it should contain no validation problems.
        ConfigMappingContext context = ConfigMappingContext.builder().build();

        // The problems list must never be {@code null}.
        List<ConfigValidationException.Problem> problems = context.getProblems();
        assertNotNull("Problems list should not be null", problems);

        // With a newly created context and no validation performed, the list must be empty.
        assertTrue("Problems list should be empty for a fresh context", problems.isEmpty());

        // For completeness, verify that the list is immutable – attempts to modify it should fail.
        try {
            problems.add(Mockito.mock(ConfigValidationException.Problem.class));
            fail("Problems list should be immutable and not allow addition");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
