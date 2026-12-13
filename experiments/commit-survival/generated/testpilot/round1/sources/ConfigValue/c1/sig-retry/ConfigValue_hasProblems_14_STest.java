package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConfigValue#hasProblems()}.
 */
public class ConfigValue_hasProblems_14_STest {

    @Test
    public void testHasProblems() {
        // -----------------------------------------------------------------
        // 1. ConfigValue without any problems should report false
        // -----------------------------------------------------------------
        ConfigValue noProblem = ConfigValue.builder()
                .withName("my.prop")          // name
                .withValue("someValue")       // value
                .withSourceName("my-source")  // source name
                .withSourceOrdinal(100)       // source ordinal
                .withExpression(false)        // isExpression
                .withSecret(false)            // isSecret
                .build();

        assertFalse("ConfigValue without problems must return false from hasProblems()", noProblem.hasProblems());

        // -----------------------------------------------------------------
        // 2. ConfigValue with at least one problem should report true
        // -----------------------------------------------------------------
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        // The available constructors for Problem are Problem(String) and Problem(RuntimeException)
        // Using the RuntimeException constructor to create a problem instance.
        problems.add(new ConfigValidationException.Problem(new RuntimeException("invalid value")));

        ConfigValue withProblem = ConfigValue.builder()
                .withName("my.prop")
                .withValue("badValue")
                .withSourceName("my-source")
                .withSourceOrdinal(100)
                .withExpression(false)
                .withSecret(false)
                // add the problem to the builder
                .addProblem(problems.get(0))
                .build();

        assertTrue("ConfigValue with problems must return true from hasProblems()", withProblem.hasProblems());
    }
}
