package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ConfigValidationException#getProblem(int)}.
 */
public class ConfigValidationException_getProblem_3_SBTest {

    @Test
    public void testGetProblem() {
        // Create two distinct mock Problem instances
        ConfigValidationException.Problem problem0 = Mockito.mock(ConfigValidationException.Problem.class);
        ConfigValidationException.Problem problem1 = Mockito.mock(ConfigValidationException.Problem.class);

        // Build the exception with the mock problems (constructor expects an array)
        List<ConfigValidationException.Problem> problems = Arrays.asList(problem0, problem1);
        ConfigValidationException exception = new ConfigValidationException(
                problems.toArray(new ConfigValidationException.Problem[0])
        );

        // Verify that the correct problem is returned for each valid index
        assertThat(exception.getProblem(0), Matchers.sameInstance(problem0));
        assertThat(exception.getProblem(1), Matchers.sameInstance(problem1));

        // Verify that an invalid index results in the expected exception
        try {
            exception.getProblem(2);
            fail("Expected ArrayIndexOutOfBoundsException for index 2");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected path
        }

        try {
            exception.getProblem(-1);
            fail("Expected ArrayIndexOutOfBoundsException for index -1");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected path
        }
    }
}
