package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;

/**
 * Tests for {@link ConfigValue#hasProblems()}.
 */
public class ConfigValue_hasProblems_14_STest {

    @Test
    public void testHasProblems() {
        // ConfigValue without any problems
        ConfigValue noProblem = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withSourceName("my-source")
                .withSourceOrdinal(100)
                .build();

        // ConfigValue with a single problem
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem(
                "Invalid value", "my.prop");
        ConfigValue withProblem = ConfigValue.builder()
                .withName("my.prop")
                .withValue("bad-value")
                .withSourceName("my-source")
                .withSourceOrdinal(100)
                .withProblems(Collections.singletonList(problem))
                .build();

        // Verify the behaviour of hasProblems()
        assertFalse("ConfigValue without problems should return false",
                noProblem.hasProblems());
        assertTrue("ConfigValue with problems should return true",
                withProblem.hasProblems());
    }
}
