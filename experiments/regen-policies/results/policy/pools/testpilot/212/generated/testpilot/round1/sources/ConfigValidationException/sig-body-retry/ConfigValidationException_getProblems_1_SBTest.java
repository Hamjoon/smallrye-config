package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConfigValidationException_getProblems_1_SBTest {

    @Test
    public void testGetProblems() {
        // Create mock Problem instances
        ConfigValidationException.Problem problem1 = Mockito.mock(ConfigValidationException.Problem.class);
        ConfigValidationException.Problem problem2 = Mockito.mock(ConfigValidationException.Problem.class);

        // Construct the exception with the mocked problems (the constructor expects a Problem[] array)
        ConfigValidationException exception = new ConfigValidationException(
                new ConfigValidationException.Problem[] { problem1, problem2 });

        // Retrieve the problems via the method under test
        ConfigValidationException.Problem[] problems = exception.getProblems();

        // Verify that the returned array contains exactly the problems supplied to the constructor,
        // in the same order.
        assertThat(problems, Matchers.arrayContaining(problem1, problem2));

        // Additional sanity checks
        assertEquals(2, problems.length);
        assertSame(problem1, problems[0]);
        assertSame(problem2, problems[1]);
    }
}
