package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConfigValidationException_getProblem_2_SBTest {

    @Test
    public void testGetProblem() {
        // Create mock Problem instances
        ConfigValidationException.Problem p0 = Mockito.mock(ConfigValidationException.Problem.class);
        ConfigValidationException.Problem p1 = Mockito.mock(ConfigValidationException.Problem.class);

        // Build the exception with the mock problems
        ConfigValidationException exception = new ConfigValidationException(p0, p1);

        // Verify that getProblem returns the correct problem for each index
        assertSame("Problem at index 0 should be p0", p0, exception.getProblem(0));
        assertSame("Problem at index 1 should be p1", p1, exception.getProblem(1));

        // Verify that an out‑of‑bounds index throws the expected exception
        try {
            exception.getProblem(2);
            fail("Expected ArrayIndexOutOfBoundsException for index 2");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected behaviour
        }
    }
}
