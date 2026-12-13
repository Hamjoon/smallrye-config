package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValue_hasProblems_13_SBTest {

    @Test
    public void testHasProblems() {
        // ConfigValue without any problems should report false
        ConfigValue noProblems = ConfigValue.builder()
                .withName("test.prop")
                .withValue("value")
                .withRawValue("value")
                .withSourceOrdinal(100)          // source name is optional; omitted because the builder no longer has withSourceName()
                .build();

        assertFalse("ConfigValue without problems must return false", noProblems.hasProblems());

        // Create a problem instance – the current API only provides a single‑String constructor
        ConfigValidationException.Problem problem =
                new ConfigValidationException.Problem("test.prop: invalid value (location)");

        // ConfigValue with a non‑empty problems list should report true
        List<ConfigValidationException.Problem> problemList = new ArrayList<>();
        problemList.add(problem);

        ConfigValue withProblems = ConfigValue.builder()
                .withName("test.prop")
                .withValue("value")
                .withRawValue("value")
                .withSourceOrdinal(100)          // source name omitted for the same reason as above
                .withProblems(problemList)
                .build();

        assertTrue("ConfigValue with problems must return true", withProblems.hasProblems());
    }
}
