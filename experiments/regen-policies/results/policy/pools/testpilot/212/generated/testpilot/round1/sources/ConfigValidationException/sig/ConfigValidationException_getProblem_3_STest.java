package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConfigValidationException#getProblem(int)}.
 */
public class ConfigValidationException_getProblem_3_STest {

    @Test
    public void testGetProblem() {
        // arrange – create a list of distinct Problem instances
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        ConfigValidationException.Problem p1 =
                new ConfigValidationException.Problem("first problem", "location1", "value1");
        ConfigValidationException.Problem p2 =
                new ConfigValidationException.Problem("second problem", "location2", "value2");
        problems.add(p1);
        problems.add(p2);

        // act – create the exception with the prepared problems
        ConfigValidationException exception = new ConfigValidationException(problems);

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
