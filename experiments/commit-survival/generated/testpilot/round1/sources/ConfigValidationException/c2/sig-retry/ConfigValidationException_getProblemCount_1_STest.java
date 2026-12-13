package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigValidationException#getProblemCount()}.
 */
public class ConfigValidationException_getProblemCount_1_STest {

    @Test
    public void testGetProblemCount() {
        // Create two mock problems (the problem type is the inner interface of ConfigValidationException)
        ConfigValidationException.ConfigValidationProblem problem1 = Mockito.mock(ConfigValidationException.ConfigValidationProblem.class);
        ConfigValidationException.ConfigValidationProblem problem2 = Mockito.mock(ConfigValidationException.ConfigValidationProblem.class);

        // Assemble them into a list
        List<ConfigValidationException.ConfigValidationProblem> problems = new ArrayList<>();
        problems.add(problem1);
        problems.add(problem2);

        // Create the exception with the list
        ConfigValidationException exception = new ConfigValidationException(problems);

        // Verify that the problem count matches the list size
        assertEquals("Problem count should reflect the number of supplied problems", 2, exception.getProblemCount());

        // Also verify that an empty list yields a count of zero
        ConfigValidationException emptyException = new ConfigValidationException(new ArrayList<>());
        assertEquals("Problem count should be zero when no problems are supplied", 0, emptyException.getProblemCount());
    }
}
