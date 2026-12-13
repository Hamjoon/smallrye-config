package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link ConfigValue#getProblems()}.
 */
public class ConfigValue_getProblems_14_STest {

    @Test
    public void testGetProblems() {
        // Prepare a list of problems – the current SmallRye Config version only
        // provides a single‑argument constructor for Problem (the message).
        List<ConfigValidationException.Problem> expectedProblems = new ArrayList<>();
        expectedProblems.add(new ConfigValidationException.Problem("first problem"));
        expectedProblems.add(new ConfigValidationException.Problem("second problem"));

        // Build a ConfigValue that contains the problems
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withProblems(expectedProblems)
                .build();

        // Retrieve the problems from the ConfigValue
        List<ConfigValidationException.Problem> actualProblems = configValue.getProblems();

        // Verify that the returned list is the same (by content) as the one we supplied
        assertThat(actualProblems, is(notNullValue()));
        assertThat(actualProblems, hasSize(expectedProblems.size()));
        assertThat(actualProblems, containsInAnyOrder(expectedProblems.toArray()));
    }
}
