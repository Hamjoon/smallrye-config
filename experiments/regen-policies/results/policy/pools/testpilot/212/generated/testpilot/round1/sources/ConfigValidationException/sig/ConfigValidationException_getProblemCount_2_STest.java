package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationProblem;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConfigValidationException#getProblemCount()}.
 */
public class ConfigValidationException_getProblemCount_2_STest {

    @Test
    public void testGetProblemCount() {
        // Prepare a list with a known number of problems (using mocks)
        List<ConfigValidationProblem> problems = new ArrayList<>();
        problems.add(Mockito.mock(ConfigValidationProblem.class));
        problems.add(Mockito.mock(ConfigValidationProblem.class));
        problems.add(Mockito.mock(ConfigValidationProblem.class));

        // Create the exception with the prepared list
        ConfigValidationException exception = new ConfigValidationException(problems);

        // Verify that getProblemCount returns the exact size of the list
        assertEquals("Problem count should match the number of supplied problems", 
                     problems.size(), exception.getProblemCount());
    }
}
