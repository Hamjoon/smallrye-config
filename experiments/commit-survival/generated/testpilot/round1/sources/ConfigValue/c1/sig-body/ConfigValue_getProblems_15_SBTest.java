package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

public class ConfigValue_getProblems_15_SBTest {

    @Test
    public void testGetProblems() {
        // ----- scenario 1: ConfigValue with problems -----
        ConfigValidationException.Problem problem =
                new ConfigValidationException.Problem("my.prop", "bad", "Invalid value");
        List<ConfigValidationException.Problem> problemList = Collections.singletonList(problem);

        ConfigValue withProblems = ConfigValue.builder()
                .withName("my.prop")
                .withValue("bad")
                .withRawValue("bad")
                .withSourceName("source")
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
            returnedProblems.add(new ConfigValidationException.Problem("other", "val", "reason"));
            fail("Expected UnsupportedOperationException because the problems list should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // ----- scenario 2: ConfigValue without problems -----
        ConfigValue withoutProblems = ConfigValue.builder()
                .withName("other.prop")
                .withValue("good")
                .withRawValue("good")
                .withSourceName("source")
                .withSourceOrdinal(100)
                .withProfile("dev")
                .build(); // no withProblems call

        List<ConfigValidationException.Problem> emptyProblems = withoutProblems.getProblems();
        assertTrue("Problems list should be empty when none were supplied", emptyProblems.isEmpty());
    }
}
