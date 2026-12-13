package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests the {@link ConfigValue#noProblems()} method.
 */
public class ConfigValue_noProblems_22_SBTest {

    @Test
    public void testNoProblems() {
        // Create a problem instance that we will attach to a ConfigValue
        ConfigValidationException.Problem problem =
                ConfigValidationException.problem("my.prop", "bad", "invalid value");

        // Build a ConfigValue that contains the problem
        ConfigValue original = ConfigValue.builder()
                                          .withName("my.prop")
                                          .withValue("bad")
                                          .withProblem(problem)
                                          .build();

        // Verify that the original ConfigValue really contains the problem
        List<ConfigValidationException.Problem> originalProblems = original.getProblems();
        assertNotNull("Original problems list must not be null", originalProblems);
        assertEquals("Original ConfigValue should contain exactly one problem", 1, originalProblems.size());
        assertSame("The problem stored must be the one we created", problem, originalProblems.get(0));

        // Invoke noProblems() – it should return a new ConfigValue without any problems
        ConfigValue cleaned = original.noProblems();

        // The returned instance must be a different object (the builder creates a new ConfigValue)
        assertNotSame("noProblems() should return a new ConfigValue instance", original, cleaned);

        // All other attributes must be preserved
        assertEquals("Name must be preserved", original.getName(), cleaned.getName());
        assertEquals("Value must be preserved", original.getValue(), cleaned.getValue());
        assertEquals("Source name must be preserved", original.getSourceName(), cleaned.getSourceName());
        assertEquals("Source ordinal must be preserved", original.getSourceOrdinal(), cleaned.getSourceOrdinal());

        // The cleaned ConfigValue must have an empty problems list
        List<ConfigValidationException.Problem> cleanedProblems = cleaned.getProblems();
        assertNotNull("Cleaned problems list must not be null", cleanedProblems);
        assertTrue("Cleaned ConfigValue should have no problems", cleanedProblems.isEmpty());
    }
}
