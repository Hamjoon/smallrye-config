package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationProblem;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class ConfigValidationException_getProblemCount_2_SBTest {

    @Test
    public void testGetProblemCount() {
        // Create two mock problem instances
        ConfigValidationProblem problem1 = Mockito.mock(ConfigValidationProblem.class);
        ConfigValidationProblem problem2 = Mockito.mock(ConfigValidationProblem.class);

        // Build the exception with the two problems
        ConfigValidationException exception = new ConfigValidationException(problem1, problem2);

        // Verify that getProblemCount reports the correct number of problems
        assertThat("Problem count should be 2 when two problems are supplied",
                exception.getProblemCount(), is(2));

        // Also verify that the method works for a single problem
        ConfigValidationException singleProblemException = new ConfigValidationException(problem1);
        assertThat("Problem count should be 1 when a single problem is supplied",
                singleProblemException.getProblemCount(), is(1));
    }
}
