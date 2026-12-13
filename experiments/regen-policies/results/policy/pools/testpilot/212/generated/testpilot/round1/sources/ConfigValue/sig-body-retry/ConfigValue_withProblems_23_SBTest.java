package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValue_withProblems_23_SBTest {

    @Test
    public void testWithProblems() {
        // Build a baseline ConfigValue with no problems.
        // Only the mandatory fields are set to avoid using builder methods that may not exist
        // in the version of SmallRye Config used for the test.
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .build();

        // Verify the original has no problems
        assertTrue("Original ConfigValue should have no problems", original.getProblems().isEmpty());

        // Create a mock Problem instance
        ConfigValidationException.Problem mockProblem = Mockito.mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> problemList = new ArrayList<>();
        problemList.add(mockProblem);

        // Invoke withProblems
        ConfigValue withProblems = original.withProblems(problemList);

        // The returned ConfigValue must contain the supplied problems
        assertEquals("Problems list should be the one supplied", problemList, withProblems.getProblems());

        // All other attributes must remain unchanged
        assertEquals(original.getName(), withProblems.getName());
        assertEquals(original.getValue(), withProblems.getValue());
        assertEquals(original.getSourceName(), withProblems.getSourceName());
        assertEquals(original.getSourceOrdinal(), withProblems.getSourceOrdinal());
    }
}
