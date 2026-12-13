package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValidationException_getProblemCount_1_SBTest {

    @Test
    public void testGetProblemCount() {
        // Create two problem instances
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem(
                "my.prop.one", "value1", "must be a positive integer");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem(
                "my.prop.two", "value2", "must match pattern XYZ");

        // Build the exception with the two problems
        ConfigValidationException exceptionWithTwo = new ConfigValidationException(
                "validation failed", p1, p2);

        // Verify that getProblemCount reports the correct number
        assertEquals("Problem count should be 2 when two problems are supplied",
                2, exceptionWithTwo.getProblemCount());

        // Build an exception with no problems (empty var‑args)
        ConfigValidationException exceptionEmpty = new ConfigValidationException("no problems");

        // Verify that the count is zero
        assertEquals("Problem count should be 0 when no problems are supplied",
                0, exceptionEmpty.getProblemCount());
    }
}
