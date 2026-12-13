package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link ConfigValue#hasProblems()}.
 */
public class ConfigValue_hasProblems_14_STest {

    @Test
    public void testHasProblems() {
        // -----------------------------------------------------------------
        // 1. ConfigValue without any problems should report false
        // -----------------------------------------------------------------
        ConfigValue noProblem = new ConfigValue(
                "my.prop",                     // name
                "someValue",                   // value
                "my-source",                  // source name
                100,                           // source ordinal
                false,                         // isExpression
                false,                         // isSecret
                Collections.emptyList()        // problems
        );

        assertFalse("ConfigValue without problems must return false from hasProblems()", noProblem.hasProblems());

        // -----------------------------------------------------------------
        // 2. ConfigValue with at least one problem should report true
        // -----------------------------------------------------------------
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problems.add(new ConfigValidationException.Problem("my.prop", "invalid value"));

        ConfigValue withProblem = new ConfigValue(
                "my.prop",
                "badValue",
                "my-source",
                100,
                false,
                false,
                problems
        );

        assertTrue("ConfigValue with problems must return true from hasProblems()", withProblem.hasProblems());
    }
}
