package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;

/**
 * Tests for {@link ConfigValue#noProblems()}.
 */
public class ConfigValue_noProblems_24_SBTest {

    @Test
    public void testNoProblems() {
        // create a problem that will be attached to the ConfigValue
        ConfigValidationException.Problem problem =
                new ConfigValidationException.Problem("invalid value", "my.prop", "mySource");

        // build a ConfigValue that contains the problem
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .withProblems(Collections.singletonList(problem))
                .build();

        // invoke the method under test
        ConfigValue withoutProblems = original.noProblems();

        // original still has the problem (sanity check)
        assertThat(original.getProblems(), hasSize(1));

        // the returned ConfigValue must have no problems
        assertThat(withoutProblems.getProblems(), empty());

        // all other attributes must be preserved
        assertEquals(original.getName(), withoutProblems.getName());
        assertEquals(original.getValue(), withoutProblems.getValue());
        assertEquals(original.getSourceName(), withoutProblems.getSourceName());
        assertEquals(original.getSourceOrdinal(), withoutProblems.getSourceOrdinal());
    }
}
