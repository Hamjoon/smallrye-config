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
        // Build a ConfigValue without any problems
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withSourceName("source")
                .withSourceOrdinal(100)
                .withSecret(false)
                .withExpression(false)
                .withDefaultValue(false)
                .withProfileSpecific(false)
                .build();

        // Create a list of problems to attach
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problems.add(new ConfigValidationException.Problem("my.prop", "Problem 1"));
        problems.add(new ConfigValidationException.Problem("my.prop", "Problem 2"));

        // Invoke the method under test
        ConfigValue withProblems = original.withProblems(problems);

        // Verify that all original attributes are unchanged
        assertEquals(original.getName(), withProblems.getName());
        assertEquals(original.getValue(), withProblems.getValue());
        assertEquals(original.getRawValue(), withProblems.getRawValue());
        assertEquals(original.getSourceName(), withProblems.getSourceName());
        assertEquals(original.getSourceOrdinal(), withProblems.getSourceOrdinal());
        assertEquals(original.isSecret(), withProblems.isSecret());
        assertEquals(original.isExpression(), withProblems.isExpression());
        assertEquals(original.isDefaultValue(), withProblems.isDefaultValue());
        assertEquals(original.isProfileSpecific(), withProblems.isProfileSpecific());

        // Verify that the new ConfigValue contains exactly the supplied problems
        assertThat(withProblems.getProblems(), Matchers.containsInAnyOrder(problems.toArray()));

        // The original ConfigValue should still have an empty problem list
        assertTrue(original.getProblems().isEmpty());
    }
}
