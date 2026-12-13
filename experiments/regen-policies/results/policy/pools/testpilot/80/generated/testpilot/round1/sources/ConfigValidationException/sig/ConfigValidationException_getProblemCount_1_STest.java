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
public class ConfigValidationException_getProblemCount_1_STest {

    @Test
    public void testGetProblemCount() {
        // ---- test with a non‑empty list of problems ----
        List<ConfigValidationProblem> problems = new ArrayList<>();
        problems.add(Mockito.mock(ConfigValidationProblem.class));
        problems.add(Mockito.mock(ConfigValidationProblem.class));
        problems.add(Mockito.mock(ConfigValidationProblem.class));

        ConfigValidationException exception = new ConfigValidationException(problems);
        assertEquals("Problem count should match the number of supplied problems", 3, exception.getProblemCount());

        // ---- test with an empty list of problems ----
        ConfigValidationException emptyException = new ConfigValidationException(new ArrayList<>());
        assertEquals("Problem count should be zero when no problems are supplied", 0, emptyException.getProblemCount());
    }
}
