package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValidationException_getProblem_2_STest {

    @Test
    public void testGetProblem() {
        // Arrange – create two distinct Problem instances using the available constructor
        Problem p1 = new Problem("my.prop.one – must be non‑null");
        Problem p2 = new Problem("my.prop.two – must be a number");

        // Act – create the exception with the array of problems (the API expects a var‑args/array)
        ConfigValidationException exception = new ConfigValidationException(new Problem[] { p1, p2 });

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
