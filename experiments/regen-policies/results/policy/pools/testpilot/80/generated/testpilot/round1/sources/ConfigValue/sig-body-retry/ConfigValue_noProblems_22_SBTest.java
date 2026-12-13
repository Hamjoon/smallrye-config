package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConfigValue#noProblems()}.
 */
public class ConfigValue_noProblems_22_SBTest {

    @Test
    public void testNoProblems() {
        // Mock a ConfigSource – the concrete type is not important for this test
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);

        // Mock a validation problem (the concrete constructor is not needed for the test)
        ConfigValidationException.Problem problem = Mockito.mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> problems = Collections.singletonList(problem);

        // Build a ConfigValue that contains the problem
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("bad-value")
                .withSourceOrdinal(100)
                .withConfigSource(mockSource)
                .withProblems(problems)
                .build();

        // Invoke the method under test
        ConfigValue withoutProblems = original.noProblems();

        // Verify that all metadata is preserved
        assertEquals(original.getName(), withoutProblems.getName());
        assertEquals(original.getValue(), withoutProblems.getValue());
        assertEquals(original.getSourceName(), withoutProblems.getSourceName());
        assertEquals(original.getSourceOrdinal(), withoutProblems.getSourceOrdinal());

        // Verify that the problems list is now empty
        assertThat(withoutProblems.getProblems(), Matchers.empty());
    }
}
