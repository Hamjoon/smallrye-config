package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import org.mockito.Mockito;

public class ConfigValue_hasProblems_13_SBTest {

    @Test
    public void testHasProblems() {
        // No problems (null)
        ConfigValue cvNull = new ConfigValue("my.key", "myValue", 100, "mySource", null);
        assertFalse("hasProblems() should return false when problems is null", cvNull.hasProblems());

        // No problems (empty list)
        ConfigValue cvEmpty = new ConfigValue("my.key", "myValue", 100, "mySource", Collections.emptyList());
        assertFalse("hasProblems() should return false when problems list is empty", cvEmpty.hasProblems());

        // At least one problem
        ConfigValidationException.Problem problem = Mockito.mock(ConfigValidationException.Problem.class);
        ConfigValue cvWithProblem = new ConfigValue("my.key", "myValue", 100, "mySource",
                Collections.singletonList(problem));
        assertTrue("hasProblems() should return true when problems list is non‑empty", cvWithProblem.hasProblems());
    }
}
