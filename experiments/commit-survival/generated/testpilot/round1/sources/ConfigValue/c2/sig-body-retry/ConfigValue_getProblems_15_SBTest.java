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
        // The current API provides a Problem constructor that only accepts the property name.
        ConfigValidationException.Problem problem =
                new ConfigValidationException.Problem("my.prop");
        List<ConfigValidationException.Problem> problemList = Collections.singletonList(problem);

        ConfigValue withProblem = ConfigValue.builder()
                .withName("my.prop")          // name
                .withValue("value")           // value
                .withRawValue("raw")           // rawValue
                .withSourceName("source")     // sourceName
                .withSourceOrdinal(100)       // sourceOrdinal
                .withExpression(false)        // isExpression
                .withProblems(problemList)     // problems
                .build();

        // the list returned must contain the problem we supplied
        assertThat(withProblem.getProblems(), contains(problem));

        // the returned list must be unmodifiable
        try {
            withProblem.getProblems().add(new ConfigValidationException.Problem("other"));
            fail("Expected UnsupportedOperationException when modifying the problems list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // ----- scenario 2: ConfigValue without problems -----
        ConfigValue withoutProblem = ConfigValue.builder()
                .withName("other.prop")
                .withValue("otherValue")
                .withRawValue("otherRaw")
                .withSourceName("otherSource")
                .withSourceOrdinal(200)
                .withExpression(false)
                .withProblems(Collections.emptyList())
                .build();

        // should return an empty list
        assertTrue(withoutProblem.getProblems().isEmpty());
        // also verify the list is the immutable empty list instance
        assertThat(withoutProblem.getProblems(), sameInstance(Collections.emptyList()));
    }
}
