package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValidationException_getProblemCount_1_SBTest {

    @Test
    public void testGetProblemCount() {
        // Create two problem instances using the provided factory method
        ConfigValidationException.Problem p1 = ConfigValidationException.problem(
                "my.prop.one", "value1", "must be a positive integer");
        ConfigValidationException.Problem p2 = ConfigValidationException.problem(
                "my.prop.two", "value2", "must match pattern XYZ");

        // Build the exception with the two problems (the constructor accepts only Problem…)
        ConfigValidationException exceptionWithTwo = new ConfigValidationException(p1, p2);

        // Verify that getProblemCount reports the correct number
        assertEquals("Problem count should be 2 when two problems are supplied",
                2, exceptionWithTwo.getProblemCount());

        // Build an exception with no problems (empty var‑args)
        ConfigValidationException exceptionEmpty = new ConfigValidationException();

        // Verify that the count is zero
        assertEquals("Problem count should be 0 when no problems are supplied",
                0, exceptionEmpty.getProblemCount());
    }
}
