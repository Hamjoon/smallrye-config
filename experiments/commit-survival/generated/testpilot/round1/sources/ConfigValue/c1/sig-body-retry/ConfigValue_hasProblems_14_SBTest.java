package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class ConfigValue_hasProblems_14_SBTest {

    @Test
    public void testHasProblems() {
        // No problems set (null)
        ConfigValue noProblems = ConfigValue.builder()
                .withName("noProblems")
                .withValue("value")
                .build();
        assertFalse(noProblems.hasProblems());

        // Explicitly set an empty problems list
        ConfigValue emptyProblems = ConfigValue.builder()
                .withName("emptyProblems")
                .withValue("value")
                .withProblems(Collections.emptyList())
                .build();
        assertFalse(emptyProblems.hasProblems());

        // Set a non‑empty problems list
        // The Problem class only provides a single‑argument constructor in this version of the API,
        // so we use that constructor (the reason/message can be omitted for the purpose of this test).
        ConfigValidationException.Problem problem =
                new ConfigValidationException.Problem("badKey");
        ConfigValue withProblem = ConfigValue.builder()
                .withName("withProblem")
                .withValue("value")
                .withProblems(Collections.singletonList(problem))
                .build();
        assertTrue(withProblem.hasProblems());
    }
}
