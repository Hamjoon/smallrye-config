package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ConfigValidationException#getProblemCount()}.
 *
 * <p>The original test failed because the class {@code ConfigValidationProblem}
 * does not exist as a top‑level type in the {@code io.smallrye.config} package.
 * In the current SmallRye Config API the problem type is a static inner
 * interface of {@link ConfigValidationException}.  The test now references
 * that inner type directly and creates mock instances of it.</p>
 */
public class ConfigValidationException_getProblemCount_2_SBTest {

    @Test
    public void testGetProblemCount() {
        // Create two mock problem instances of the inner interface
        ConfigValidationException.ConfigValidationProblem problem1 =
                Mockito.mock(ConfigValidationException.ConfigValidationProblem.class);
        ConfigValidationException.ConfigValidationProblem problem2 =
                Mockito.mock(ConfigValidationException.ConfigValidationProblem.class);

        // Build the exception with the two problems
        ConfigValidationException exception = new ConfigValidationException(problem1, problem2);

        // Verify that getProblemCount reports the correct number of problems
        assertThat("Problem count should be 2 when two problems are supplied",
                exception.getProblemCount(), is(2));

        // Also verify that the method works for a single problem
        ConfigValidationException singleProblemException =
                new ConfigValidationException(problem1);
        assertThat("Problem count should be 1 when a single problem is supplied",
                singleProblemException.getProblemCount(), is(1));
    }
}
