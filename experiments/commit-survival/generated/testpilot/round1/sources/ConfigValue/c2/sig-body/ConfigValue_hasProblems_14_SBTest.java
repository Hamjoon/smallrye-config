package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValue_hasProblems_14_SBTest {

    @Test
    public void testHasProblems() {
        // case 1: problems == null -> should be false
        ConfigValue cvNull = new ConfigValue("prop.null", "value", "source", 100, null);
        assertFalse("hasProblems() must return false when problems is null", cvNull.hasProblems());

        // case 2: problems is an empty list -> should be false
        ConfigValue cvEmpty = new ConfigValue("prop.empty", "value", "source", 100,
                Collections.emptyList());
        assertFalse("hasProblems() must return false when problems list is empty", cvEmpty.hasProblems());

        // case 3: problems contains at least one entry -> should be true
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problems.add(new ConfigValidationException.Problem("prop.bad", "invalid value"));
        ConfigValue cvWithProblem = new ConfigValue("prop.bad", "bad", "source", 100, problems);
        assertTrue("hasProblems() must return true when problems list is non‑empty", cvWithProblem.hasProblems());
    }
}
