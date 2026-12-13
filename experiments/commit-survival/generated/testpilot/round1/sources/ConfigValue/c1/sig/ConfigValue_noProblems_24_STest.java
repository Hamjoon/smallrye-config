package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collections;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ConfigValue#noProblems()}.
 */
public class ConfigValue_noProblems_24_STest {

    @Test
    public void testNoProblems() {
        // Create a problem that would normally be attached to a ConfigValue
        ConfigValidationException.Problem problem =
                new ConfigValidationException.Problem("Invalid value", "my.prop", "bad");

        // Build a ConfigValue that contains the problem
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("bad")
                .withRawValue("bad")
                .withSourceName("my-source")
                .withSourceOrdinal(100)
                .withProblems(Collections.singletonList(problem))
                .build();

        // Verify the original really has the problem
        assertThat(original.getProblems(), Matchers.hasSize(1));

        // Invoke the method under test
        ConfigValue withoutProblems = original.noProblems();

        // The returned ConfigValue must have an empty problem list
        assertThat(withoutProblems.getProblems(), Matchers.empty());

        // All other attributes must be unchanged
        assertEquals(original.getName(), withoutProblems.getName());
        assertEquals(original.getValue(), withoutProblems.getValue());
        assertEquals(original.getRawValue(), withoutProblems.getRawValue());
        assertEquals(original.getSourceName(), withoutProblems.getSourceName());
        assertEquals(original.getSourceOrdinal(), withoutProblems.getSourceOrdinal());
        assertEquals(original.getConfigSource(), withoutProblems.getConfigSource());
        assertEquals(original.getLocation(), withoutProblems.getLocation());
    }
}
