package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValue_hasProblems_13_STest {

    @Test
    public void testHasProblems() {
        // ConfigValue without any problems
        ConfigValue noProblem = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .build();

        assertFalse("ConfigValue should report no problems when the problem list is empty",
                noProblem.hasProblems());

        // ConfigValue with a single problem
        ConfigValidationException.Problem problem =
                ConfigValidationException.Problem.of("my.prop", "Invalid value");
        List<ConfigValidationException.Problem> problemList = Collections.singletonList(problem);

        ConfigValue withProblem = ConfigValue.builder()
                .withName("my.prop")
                .withValue("badValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withProblems(problemList)
                .build();

        assertTrue("ConfigValue should report problems when the problem list is non‑empty",
                withProblem.hasProblems());
    }
}
