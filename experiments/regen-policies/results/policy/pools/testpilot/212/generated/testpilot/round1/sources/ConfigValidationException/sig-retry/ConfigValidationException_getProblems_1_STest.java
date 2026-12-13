package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigValidationException_getProblems_1_STest {

    @Test
    public void testGetProblems() {
        // Create mock Problem instances (the inner static class of ConfigValidationException)
        ConfigValidationException.Problem problem1 = Mockito.mock(ConfigValidationException.Problem.class);
        ConfigValidationException.Problem problem2 = Mockito.mock(ConfigValidationException.Problem.class);

        // Construct the exception with the mocked problems using the correct constructor
        ConfigValidationException exception = new ConfigValidationException(
                new ConfigValidationException.Problem[] { problem1, problem2 });

        // Retrieve the problems array
        ConfigValidationException.Problem[] problems = exception.getProblems();

        // Verify the array is not null and has the expected size
        assertNotNull("Problems array should not be null", problems);
        assertEquals("Problems array should contain exactly 2 elements", 2, problems.length);

        // Verify the returned array contains the same problem instances in the same order
        assertSame("First problem should be the same instance passed to the constructor", problem1, problems[0]);
        assertSame("Second problem should be the same instance passed to the constructor", problem2, problems[1]);
    }
}
