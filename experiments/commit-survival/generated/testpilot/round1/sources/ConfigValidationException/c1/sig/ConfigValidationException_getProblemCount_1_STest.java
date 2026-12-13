package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationProblem;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import static org.mockito.Mockito.*;

public class ConfigValidationException_getProblemCount_1_STest {

    @Test
    public void testGetProblemCount() {
        // Create two mock ConfigValidationProblem instances
        ConfigValidationProblem problem1 = mock(ConfigValidationProblem.class);
        ConfigValidationProblem problem2 = mock(ConfigValidationProblem.class);

        // Assemble them into a list
        List<ConfigValidationProblem> problems = new ArrayList<>();
        problems.add(problem1);
        problems.add(problem2);

        // Create the exception with the list of problems
        ConfigValidationException exception = new ConfigValidationException(problems);

        // Verify that getProblemCount returns the correct size
        assertEquals("Problem count should match the number of supplied problems", 2, exception.getProblemCount());
    }
}
