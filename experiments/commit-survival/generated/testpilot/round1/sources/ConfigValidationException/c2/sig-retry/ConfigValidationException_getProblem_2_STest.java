package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConfigValidationException#getProblem(int)}.
 */
public class ConfigValidationException_getProblem_2_STest {

    @Test
    public void testGetProblem() {
        // Create two distinct mock Problem instances
        ConfigValidationException.Problem problem0 = Mockito.mock(ConfigValidationException.Problem.class);
        ConfigValidationException.Problem problem1 = Mockito.mock(ConfigValidationException.Problem.class);

        // Populate the list that will be passed to the exception
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problems.add(problem0);
        problems.add(problem1);

        // Construct the exception with the prepared array (the constructor expects a Problem[])
        ConfigValidationException exception = new ConfigValidationException(
                problems.toArray(new ConfigValidationException.Problem[0]));

        // Verify that getProblem returns the correct element for each valid index
        assertSame("Problem at index 0 should be the first mock", problem0, exception.getProblem(0));
        assertSame("Problem at index 1 should be the second mock", problem1, exception.getProblem(1));

        // Verify that an out‑of‑bounds index results in the expected exception
        try {
            exception.getProblem(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException expected) {
            // expected – nothing to do
        }

        try {
            exception.getProblem(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected – nothing to do
        }
    }
}
