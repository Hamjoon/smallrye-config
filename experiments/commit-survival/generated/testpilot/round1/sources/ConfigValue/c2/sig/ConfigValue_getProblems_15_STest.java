package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests the {@link ConfigValue#getProblems()} method.
 */
public class ConfigValue_getProblems_15_STest {

    @Test
    public void testGetProblems() {
        // Create a single problem instance
        Problem problem = new Problem("my.prop", "bad-value", "Invalid configuration value", null);
        List<Problem> expectedProblems = Collections.singletonList(problem);

        // Build a ConfigValue that contains the problem list
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("bad-value")
                .withRawValue("bad-value")
                .withSourceName("test-source")
                .withSourceOrdinal(100)
                .withProblems(expectedProblems)
                .build();

        // Verify that getProblems() returns the list we supplied
        List<Problem> actualProblems = configValue.getProblems();
        assertEquals("The problems list should match the one supplied to the builder",
                expectedProblems, actualProblems);
    }
}
