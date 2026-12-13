package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConfigValue#withProblems(java.util.List)}.
 */
public class ConfigValue_withProblems_25_STest {

    @Test
    public void testWithProblems() {
        // Build a ConfigValue with the minimal set of attributes that are guaranteed
        // to be present in all SmallRye Config versions.
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .build();

        // Create a list of problems to attach.  The {@code Problem} class in the
        // current SmallRye Config version only provides a single‑argument constructor.
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problems.add(new ConfigValidationException.Problem("Problem 1"));
        problems.add(new ConfigValidationException.Problem("Problem 2"));

        // Invoke the method under test.
        ConfigValue withProblems = original.withProblems(problems);

        // Verify that the original attributes are unchanged.
        assertEquals(original.getName(), withProblems.getName());
        assertEquals(original.getValue(), withProblems.getValue());
        assertEquals(original.getRawValue(), withProblems.getRawValue());

        // Verify that the new ConfigValue contains exactly the supplied problems.
        assertThat(withProblems.getProblems(), Matchers.containsInAnyOrder(problems.toArray()));

        // The original ConfigValue should still have an empty problem list.
        assertTrue(original.getProblems().isEmpty());
    }
}
