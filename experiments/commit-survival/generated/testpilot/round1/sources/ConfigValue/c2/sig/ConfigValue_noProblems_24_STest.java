package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConfigValue#noProblems()}.
 */
public class ConfigValue_noProblems_24_STest {

    @Test
    public void testNoProblems() {
        // Prepare a ConfigValue that contains a single validation problem
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problems.add(new ConfigValidationException.Problem("my.key", "invalid value"));
        ConfigValue original = new ConfigValue(
                "my.key",                     // name
                "bad-value",                  // value
                "my-source",                  // source name
                100,                          // source ordinal
                problems);                    // problems list

        // Invoke the method under test
        ConfigValue withoutProblems = original.noProblems();

        // The returned instance must have the same metadata as the original
        assertEquals(original.getName(), withoutProblems.getName());
        assertEquals(original.getValue(), withoutProblems.getValue());
        assertEquals(original.getSourceName(), withoutProblems.getSourceName());
        assertEquals(original.getSourceOrdinal(), withoutProblems.getSourceOrdinal());

        // And it must contain **no** validation problems
        assertTrue("Problems list should be empty after noProblems()", 
                   withoutProblems.getProblems().isEmpty());

        // Ensure the original instance is unchanged (defensive copy semantics)
        assertEquals(1, original.getProblems().size());
        assertSame(problems.get(0), original.getProblems().get(0));
    }
}
