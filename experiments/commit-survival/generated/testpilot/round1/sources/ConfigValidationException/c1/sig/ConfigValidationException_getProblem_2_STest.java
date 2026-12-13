package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

public class ConfigValidationException_getProblem_2_STest {

    @Test
    public void testGetProblem() {
        // Arrange – create two distinct Problem instances
        Problem p1 = new Problem("my.prop.one", "value1", "must be non‑null", "locationA");
        Problem p2 = new Problem("my.prop.two", "value2", "must be a number", "locationB");
        List<Problem> problems = Arrays.asList(p1, p2);

        // Act – create the exception with the list of problems
        ConfigValidationException exception = new ConfigValidationException(problems);

        // Assert – verify that getProblem returns the correct element for each index
        assertSame("Problem at index 0 should be the first one supplied", p1, exception.getProblem(0));
        assertSame("Problem at index 1 should be the second one supplied", p2, exception.getProblem(1));

        // Assert – verify that an out‑of‑range index throws the expected exception
        try {
            exception.getProblem(2);
            fail("Expected IndexOutOfBoundsException when accessing index 2");
        } catch (IndexOutOfBoundsException expected) {
            // expected path – nothing to do
        }
    }
}
