package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConfigValidationException#getProblem(int)}.
 */
public class ConfigValidationException_getProblem_2_STest {

    @Test
    public void testGetProblem() {
        // Arrange: create two Problem objects (the ConfigValue can be null – it is not used in this test)
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("first problem", null);
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("second problem", null);

        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problems.add(p1);
        problems.add(p2);

        ConfigValidationException exception = new ConfigValidationException(problems);

        // Act & Assert: verify that getProblem returns the correct Problem instances
        assertSame("Problem at index 0 should be the first one added", p1, exception.getProblem(0));
        assertSame("Problem at index 1 should be the second one added", p2, exception.getProblem(1));

        // Act & Assert: verify that an out‑of‑bounds index throws IndexOutOfBoundsException
        try {
            exception.getProblem(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception – test passes
        }
    }
}
