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
        // No problems (null) – simply don't set problems on the builder
        ConfigValue cvNull = ConfigValue.builder()
                .withName("my.key")
                .withValue("myValue")
                .withOrdinal(100)
                .withSourceName("mySource")
                .build();
        assertFalse("hasProblems() should return false when problems is null", cvNull.hasProblems());

        // No problems (empty list)
        ConfigValue cvEmpty = ConfigValue.builder()
                .withName("my.key")
                .withValue("myValue")
                .withOrdinal(100)
                .withSourceName("mySource")
                .withProblems(Collections.emptyList())
                .build();
        assertFalse("hasProblems() should return false when problems list is empty", cvEmpty.hasProblems());

        // At least one problem
        ConfigValidationException.Problem problem = Mockito.mock(ConfigValidationException.Problem.class);
        ConfigValue cvWithProblem = ConfigValue.builder()
                .withName("my.key")
                .withValue("myValue")
                .withOrdinal(100)
                .withSourceName("mySource")
                .withProblems(Collections.singletonList(problem))
                .build();
        assertTrue("hasProblems() should return true when problems list is non‑empty", cvWithProblem.hasProblems());
    }
}
