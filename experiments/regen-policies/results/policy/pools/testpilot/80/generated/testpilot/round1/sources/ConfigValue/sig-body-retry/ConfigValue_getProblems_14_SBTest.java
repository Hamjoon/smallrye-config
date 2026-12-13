package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConfigValue#getProblems()}.
 */
public class ConfigValue_getProblems_14_SBTest {

    @Test
    public void testGetProblems() {
        // ----- Scenario 1: ConfigValue with problems -----
        Problem mockProblem = Mockito.mock(Problem.class);
        ConfigValue withProblems = ConfigValue.builder()
                .withName("test.name")
                .withValue("test.value")
                .withRawValue("test.raw")
                // source name is optional for this test; omitted to keep compatibility with all builder versions
                .withSourceOrdinal(100)
                .withProblems(Collections.singletonList(mockProblem))
                .build();

        List<Problem> problems = withProblems.getProblems();

        // the list should contain exactly the problem we supplied
        assertThat(problems, Matchers.hasSize(1));
        assertSame("The problem instance should be the one supplied to the builder", mockProblem, problems.get(0));

        // the returned list must be unmodifiable
        try {
            problems.add(Mockito.mock(Problem.class));
            fail("Expected UnsupportedOperationException when modifying the problems list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // ----- Scenario 2: ConfigValue without problems -----
        ConfigValue withoutProblems = ConfigValue.builder()
                .withName("other.name")
                .withValue("other.value")
                .withRawValue("other.raw")
                // source name omitted for the same reason as above
                .withSourceOrdinal(200)
                .build();

        List<Problem> emptyProblems = withoutProblems.getProblems();

        // should be an empty list
        assertTrue("Problems list should be empty when no problems were supplied", emptyProblems.isEmpty());
    }
}
