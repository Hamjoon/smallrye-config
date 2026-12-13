package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link ConfigValue#withProblems(List)}.
 */
public class ConfigValue_withProblems_25_SBTest {

    @Test
    public void testWithProblems() {
        // Build an original ConfigValue with no problems.
        // The current SmallRye Config API does not expose a builder method for the source name,
        // so we only set the fields that are available.
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                // .withSourceName("mySource")   // not present in the current API
                .withSourceOrdinal(100)
                .build();

        // Verify the original has an empty problems list.
        assertTrue("Original problems list should be empty", original.getProblems().isEmpty());

        // Create a list of problems to attach.
        // The Problem class only provides a constructor that accepts a single String (the message)
        // or a RuntimeException, so we use the message‑only constructor.
        List<Problem> problems = new ArrayList<>();
        problems.add(new Problem("Invalid value for my.prop"));
        problems.add(new Problem("Missing required property: other.prop"));

        // Call withProblems on the original ConfigValue.
        ConfigValue withProblems = original.withProblems(problems);

        // The returned ConfigValue must contain the supplied problems.
        assertThat(withProblems.getProblems(), Matchers.is(problems));

        // All other attributes must be unchanged.
        assertEquals(original.getName(), withProblems.getName());
        assertEquals(original.getValue(), withProblems.getValue());
        assertEquals(original.getRawValue(), withProblems.getRawValue());
        assertEquals(original.getSourceOrdinal(), withProblems.getSourceOrdinal());

        // Source name is not set in this version of the API, so both should be null.
        assertNull(original.getSourceName());
        assertNull(withProblems.getSourceName());

        // The original ConfigValue must remain unchanged (still no problems).
        assertTrue("Original ConfigValue must remain unchanged", original.getProblems().isEmpty());
    }
}
