package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConfigValue#withProblems(java.util.List)}.
 */
public class ConfigValue_withProblems_25_SBTest {

    @Test
    public void testWithProblems() {
        // -----------------------------------------------------------------
        // Build an original ConfigValue with a full set of attributes
        // -----------------------------------------------------------------
        ConfigValue original = ConfigValue.builder()
                .withName("my.key")
                .withValue("myValue")
                .withRawValue("myRaw")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .withProfile("dev")
                .build();

        // -----------------------------------------------------------------
        // Create a list of validation problems
        // -----------------------------------------------------------------
        Problem problem = new ConfigValidationException.Problem(
                "my.key",               // key
                "myValue",              // value
                "Invalid configuration" // message
        );
        List<Problem> problems = Collections.singletonList(problem);

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        ConfigValue withProblems = original.withProblems(problems);

        // -----------------------------------------------------------------
        // Verify that the returned ConfigValue contains the supplied problems
        // and that all other attributes are unchanged
        // -----------------------------------------------------------------
        assertThat(withProblems, is(not(sameInstance(original))));

        // original attributes must be preserved
        assertEquals(original.getName(), withProblems.getName());
        assertEquals(original.getValue(), withProblems.getValue());
        assertEquals(original.getRawValue(), withProblems.getRawValue());
        assertEquals(original.getSourceName(), withProblems.getSourceName());
        assertEquals(original.getSourceOrdinal(), withProblems.getSourceOrdinal());
        assertEquals(original.getProfile(), withProblems.getProfile());

        // problems must be exactly the list we supplied
        assertThat(withProblems.getProblems(), is(problems));
    }
}
