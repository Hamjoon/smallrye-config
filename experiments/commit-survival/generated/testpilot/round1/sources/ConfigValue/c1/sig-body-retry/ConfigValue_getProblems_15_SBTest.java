package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValue_getProblems_15_SBTest {

    @Test
    public void testGetProblems() {
        // ----- scenario 1: ConfigValue with problems -----
        // The current API only provides a single‑argument constructor for Problem.
        ConfigValidationException.Problem problem =
                new ConfigValidationException.Problem("my.prop");
        List<ConfigValidationException.Problem> problemList = Collections.singletonList(problem);

        ConfigValue withProblems = ConfigValue.builder()
                .withName("my.prop")
                .withValue("bad")
                .withRawValue("bad")
                // source name is not part of the builder in the current API
                .withSourceOrdinal(100)
                .withProfile("dev")
                .withProblems(problemList)
                .build();

        List<ConfigValidationException.Problem> returnedProblems = withProblems.getProblems();
        // the list should contain exactly the problem we supplied
        assertEquals(1, returnedProblems.size());
        assertSame(problem, returnedProblems.get(0));

        // the returned list must be unmodifiable
        try {
            returnedProblems.add(new ConfigValidationException.Problem("other"));
            fail("Expected UnsupportedOperationException because the problems list should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // ----- scenario 2: ConfigValue without problems -----
        ConfigValue withoutProblems = ConfigValue.builder()
                .withName("other.prop")
                .withValue("good")
                .withRawValue("good")
                .withSourceOrdinal(100)
                .withProfile("dev")
                .build(); // no withProblems call

        List<ConfigValidationException.Problem> emptyProblems = withoutProblems.getProblems();
        assertTrue("Problems list should be empty when none were supplied", emptyProblems.isEmpty());
    }
}
