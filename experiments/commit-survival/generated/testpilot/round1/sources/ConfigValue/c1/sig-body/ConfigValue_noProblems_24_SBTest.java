package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_noProblems_24_SBTest {

    @Test
    public void testNoProblems() {
        // Create a ConfigValue that contains a problem
        Problem problem = new ConfigValidationException.Problem("my.prop", "Invalid value", "bad");
        ConfigValue withProblem = ConfigValue.from()
                .withProblem(problem)
                .build();

        // Invoke the method under test
        ConfigValue result = withProblem.noProblems();

        // The returned ConfigValue must not be null
        assertNotNull(result);
        // It must contain no validation problems
        assertTrue("Expected no problems after calling noProblems()", result.getProblems().isEmpty());

        // The other attributes should be preserved
        assertEquals(withProblem.getName(), result.getName());
        assertEquals(withProblem.getValue(), result.getValue());
        assertEquals(withProblem.getSourceName(), result.getSourceName());
        assertEquals(withProblem.getSourceOrdinal(), result.getSourceOrdinal());
    }
}
