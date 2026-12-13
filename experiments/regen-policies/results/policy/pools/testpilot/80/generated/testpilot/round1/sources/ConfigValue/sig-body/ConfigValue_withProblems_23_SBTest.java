package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ConfigValue#withProblems(java.util.List)}.
 */
public class ConfigValue_withProblems_23_SBTest {

    @Test
    public void testWithProblems() {
        // Build an original ConfigValue without any problems
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withRawValue("123")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .withProfile("dev")
                .build();

        // Create a list of validation problems
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem(
                "my.prop", "123", "must be numeric");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem(
                "other.prop", "abc", "invalid value");
        List<ConfigValidationException.Problem> problems = Arrays.asList(p1, p2);

        // Invoke the method under test
        ConfigValue withProblems = original.withProblems(problems);

        // The original instance must stay unchanged
        assertTrue("Original ConfigValue should have no problems", original.getProblems().isEmpty());

        // All other attributes must be preserved
        assertEquals(original.getName(), withProblems.getName());
        assertEquals(original.getValue(), withProblems.getValue());
        assertEquals(original.getRawValue(), withProblems.getRawValue());
        assertEquals(original.getSourceName(), withProblems.getSourceName());
        assertEquals(original.getSourceOrdinal(), withProblems.getSourceOrdinal());
        assertEquals(original.getProfile(), withProblems.getProfile());

        // The new instance must contain the supplied problems list
        assertEquals("Problems list should be transferred unchanged", problems, withProblems.getProblems());
    }
}
