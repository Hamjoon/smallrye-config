package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConfigValue#getProblems()}.
 */
public class ConfigValue_getProblems_14_SBTest {

    @Test
    public void testGetProblems() {
        // ----- scenario 1: ConfigValue with a problem -----
        ConfigValidationException.Problem problem =
                ConfigValidationException.problem("my.prop", "Invalid value");

        ConfigValue withProblem = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withSource("mySource")          // source name
                .withSourceOrdinal(100)
                .withProblems(Collections.singletonList(problem))
                .build();

        List<ConfigValidationException.Problem> problems = withProblem.getProblems();

        // the list must contain exactly the problem we supplied
        assertThat(problems, Matchers.contains(problem));

        // the returned list must be unmodifiable
        try {
            problems.add(problem);
            fail("Expected UnsupportedOperationException when modifying the problems list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // ----- scenario 2: ConfigValue without any problems -----
        ConfigValue withoutProblem = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withSource("mySource")          // source name
                .withSourceOrdinal(100)
                .build();

        List<ConfigValidationException.Problem> noProblems = withoutProblem.getProblems();

        // should be an empty list
        assertTrue("Expected an empty problems list", noProblems.isEmpty());
    }
}
