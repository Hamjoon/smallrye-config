package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConfigValue#getProblems()}.
 */
public class ConfigValue_getProblems_15_SBTest {

    @Test
    public void testGetProblems() {
        // ----- scenario 1: ConfigValue with a problem -----
        ConfigValidationException.Problem problem =
                new ConfigValidationException.Problem("my.prop", "Invalid value");
        List<ConfigValidationException.Problem> problemList = Collections.singletonList(problem);

        ConfigValue withProblem = new ConfigValue(
                "my.prop",          // name
                "value",            // value
                "raw",              // rawValue
                "source",           // sourceName
                100,                // sourceOrdinal
                false,              // isExpression
                problemList);       // problems

        // the list returned must contain the problem we supplied
        assertThat(withProblem.getProblems(), contains(problem));

        // the returned list must be unmodifiable
        try {
            withProblem.getProblems().add(new ConfigValidationException.Problem("other", "msg"));
            fail("Expected UnsupportedOperationException when modifying the problems list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // ----- scenario 2: ConfigValue without problems -----
        ConfigValue withoutProblem = new ConfigValue(
                "other.prop",
                "otherValue",
                "otherRaw",
                "otherSource",
                200,
                false,
                Collections.emptyList());

        // should return an empty list
        assertTrue(withoutProblem.getProblems().isEmpty());
        // also verify the list is the immutable empty list instance
        assertThat(withoutProblem.getProblems(), sameInstance(Collections.emptyList()));
    }
}
