package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValidationException#getProblemCount()}.
 */
public class ConfigValidationException_getProblemCount_1_SBTest {

    @Test
    public void testGetProblemCount() {
        // Create two mock problems
        ConfigValidationException.ConfigValidationProblem problem1 = Mockito.mock(ConfigValidationException.ConfigValidationProblem.class);
        ConfigValidationException.ConfigValidationProblem problem2 = Mockito.mock(ConfigValidationException.ConfigValidationProblem.class);

        // Exception with two problems
        ConfigValidationException exceptionWithTwo = new ConfigValidationException(problem1, problem2);
        assertEquals("Problem count should be 2 when two problems are supplied", 2, exceptionWithTwo.getProblemCount());

        // Exception with no problems (empty array)
        ConfigValidationException exceptionEmpty = new ConfigValidationException(new ConfigValidationException.ConfigValidationProblem[0]);
        assertEquals("Problem count should be 0 when no problems are supplied", 0, exceptionEmpty.getProblemCount());
    }
}
