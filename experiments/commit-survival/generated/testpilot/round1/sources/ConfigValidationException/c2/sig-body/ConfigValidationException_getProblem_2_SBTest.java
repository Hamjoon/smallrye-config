package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValidationException_getProblem_2_SBTest {

    @Test
    public void testGetProblem() {
        // create two distinct Problem instances
        ConfigValidationException.Problem p1 =
                new ConfigValidationException.Problem("prop.one", "value1", "reason1");
        ConfigValidationException.Problem p2 =
                new ConfigValidationException.Problem("prop.two", "value2", "reason2");

        // build the exception with the problems
        ConfigValidationException exception = new ConfigValidationException(p1, p2);

        // verify that the correct Problem is returned for each valid index
        assertSame("Problem at index 0 should be the first one supplied", p1, exception.getProblem(0));
        assertSame("Problem at index 1 should be the second one supplied", p2, exception.getProblem(1));

        // verify that an out‑of‑bounds index results in the expected exception
        try {
            exception.getProblem(2);
            fail("Expected ArrayIndexOutOfBoundsException when accessing index 2");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected path – nothing to do
        }
    }
}
