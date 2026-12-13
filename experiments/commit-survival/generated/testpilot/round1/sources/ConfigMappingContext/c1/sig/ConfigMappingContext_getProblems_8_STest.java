package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingContext_getProblems_8_STest {

    @Test
    public void testGetProblems() {
        // Build a fresh ConfigMappingContext – it should contain no validation problems.
        ConfigMappingContext context = ConfigMappingContext.builder().build();

        // Retrieve the problems list.
        List<ConfigValidationException.Problem> problems = context.getProblems();

        // The list must never be null.
        assertNotNull("Problems list should not be null", problems);
        // It should be empty for a newly‑created context with no validation errors.
        assertTrue("Problems list should be empty", problems.isEmpty());

        // The returned list is expected to be immutable – attempts to modify it must fail.
        try {
            problems.add(null);
            fail("Problems list should be immutable and reject modifications");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour.
        }
    }
}
