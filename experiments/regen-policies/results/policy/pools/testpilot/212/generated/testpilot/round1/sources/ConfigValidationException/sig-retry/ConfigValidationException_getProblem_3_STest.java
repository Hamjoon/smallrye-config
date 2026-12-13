package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigValidationException#getProblem(int)}.
 */
public class ConfigValidationException_getProblem_3_STest {

    @Test
    public void testGetProblem() {
        // arrange – create Problem instances using the available constructor
        ConfigValidationException.Problem p1 =
                new ConfigValidationException.Problem("first problem");
        ConfigValidationException.Problem p2 =
                new ConfigValidationException.Problem("second problem");

        // act – create the exception with the prepared problems (array constructor)
        ConfigValidationException exception = new ConfigValidationException(
                new ConfigValidationException.Problem[] { p1, p2 });

        // assert – the problems are returned in the same order
        assertSame("Problem at index 0 should be the first one added", p1, exception.getProblem(0));
        assertSame("Problem at index 1 should be the second one added", p2, exception.getProblem(1));

        // assert – requesting an out‑of‑range index must throw IndexOutOfBoundsException
        try {
            exception.getProblem(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException expected) {
            // expected path
        }
    }
}
