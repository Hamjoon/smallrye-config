package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import static org.mockito.Mockito.*;

public class ConfigValidationException_getProblemCount_1_STest {

    @Test
    public void testGetProblemCount() {
        // Create two mock ConfigValidationProblem instances (inner class of ConfigValidationException)
        ConfigValidationException.ConfigValidationProblem problem1 =
                mock(ConfigValidationException.ConfigValidationProblem.class);
        ConfigValidationException.ConfigValidationProblem problem2 =
                mock(ConfigValidationException.ConfigValidationProblem.class);

        // Assemble them into a list
        List<ConfigValidationException.ConfigValidationProblem> problems = new ArrayList<>();
        problems.add(problem1);
        problems.add(problem2);

        // Create the exception with the list of problems
        ConfigValidationException exception = new ConfigValidationException(problems);

        // Verify that getProblemCount returns the correct size
        assertEquals("Problem count should match the number of supplied problems", 2, exception.getProblemCount());
    }
}
