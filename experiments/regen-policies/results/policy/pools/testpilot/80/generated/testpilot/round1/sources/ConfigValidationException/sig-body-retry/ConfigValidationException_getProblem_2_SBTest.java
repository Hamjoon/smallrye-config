package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValidationException_getProblem_2_SBTest {

    @Test
    public void testGetProblem() {
        // arrange – create two distinct Problem instances using the available constructors
        Problem p1 = new Problem("my.key: must be present");
        Problem p2 = new Problem("other.key: invalid value");

        // act – build the exception with the problems (the constructor expects an array)
        ConfigValidationException exception = new ConfigValidationException(new Problem[] { p1, p2 });

        // assert – verify that the correct Problem objects are returned for valid indexes
        assertSame("Problem at index 0 should be the first one supplied", p1, exception.getProblem(0));
        assertSame("Problem at index 1 should be the second one supplied", p2, exception.getProblem(1));

        // assert – verify that an out‑of‑bounds index throws the expected exception
        try {
            exception.getProblem(2);
            fail("Expected ArrayIndexOutOfBoundsException for index 2");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected path
        }
    }
}
