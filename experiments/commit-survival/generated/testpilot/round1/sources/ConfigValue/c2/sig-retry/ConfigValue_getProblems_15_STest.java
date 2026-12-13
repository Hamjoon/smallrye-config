package io.smallrye.config;

import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link ConfigValue#getProblems()} method.
 */
public class ConfigValue_getProblems_15_STest {

    @Test
    public void testGetProblems() {
        // Create a single problem instance using the factory method provided by the API
        Problem problem = Problem.of("my.prop", "bad-value", "Invalid configuration value");

        List<Problem> expectedProblems = Collections.singletonList(problem);

        // Build a ConfigValue that contains the problem list.
        // The builder in the current SmallRye Config version does not expose a
        // withSourceName method, so we only set the source ordinal.
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("bad-value")
                .withRawValue("bad-value")
                .withSourceOrdinal(100)
                .withProblems(expectedProblems)
                .build();

        // Verify that getProblems() returns the list we supplied
        List<Problem> actualProblems = configValue.getProblems();
        assertEquals("The problems list should match the one supplied to the builder",
                expectedProblems, actualProblems);
    }
}
