package io.smallrye.config;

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
        ConfigValue cvNull = ConfigValue.builder()
                .withName("prop.null")
                .withValue("value")
                .withSourceName("source")
                .withSourceOrdinal(100)
                .build(); // no problems supplied, defaults to null
        assertFalse("hasProblems() must return false when problems is null", cvNull.hasProblems());

        // case 2: problems is an empty list -> should be false
        ConfigValue cvEmpty = ConfigValue.builder()
                .withName("prop.empty")
                .withValue("value")
                .withSourceName("source")
                .withSourceOrdinal(100)
                .withProblems(Collections.emptyList())
                .build();
        assertFalse("hasProblems() must return false when problems list is empty", cvEmpty.hasProblems());

        // case 3: problems contains at least one entry -> should be true
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        // The Problem class in this version only has a single‑argument constructor
        problems.add(new ConfigValidationException.Problem("invalid value"));
        ConfigValue cvWithProblem = ConfigValue.builder()
                .withName("prop.bad")
                .withValue("bad")
                .withSourceName("source")
                .withSourceOrdinal(100)
                .withProblems(problems)
                .build();
        assertTrue("hasProblems() must return true when problems list is non‑empty", cvWithProblem.hasProblems());
    }
}
