package io.smallrye.config;

import io.smallrye.config.common.ConfigValidationProblem;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValidationException#getProblemCount()}.
 */
public class ConfigValidationException_getProblemCount_1_SBTest {

    @Test
    public void testGetProblemCount() {
        // Create two mock problems
        ConfigValidationProblem problem1 = Mockito.mock(ConfigValidationProblem.class);
        ConfigValidationProblem problem2 = Mockito.mock(ConfigValidationProblem.class);

        // Build an exception with the two problems
        ConfigValidationException exceptionWithTwo = new ConfigValidationException(problem1, problem2);
        assertEquals("Problem count should be 2 when two problems are supplied", 2, exceptionWithTwo.getProblemCount());

        // Build an exception with no problems (empty var‑args)
        ConfigValidationException exceptionEmpty = new ConfigValidationException();
        assertEquals("Problem count should be 0 when no problems are supplied", 0, exceptionEmpty.getProblemCount());
    }
}
