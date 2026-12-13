package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingContext#reportProblem(RuntimeException)}.
 */
public class ConfigMappingContext_reportProblem_9_SBTest {

    @Test
    public void testReportProblem() {
        // Mock the two arguments required by the public constructor.
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        SmallRyeConfigBuilder.MappingBuilder mappingBuilder = Mockito.mock(SmallRyeConfigBuilder.MappingBuilder.class);

        // Create the context under test.
        ConfigMappingContext context = new ConfigMappingContext(config, mappingBuilder);

        // Initially there should be no problems.
        assertTrue("Problems list should be empty before reporting", context.getProblems().isEmpty());

        // Report a problem.
        RuntimeException problem = new RuntimeException("boom");
        context.reportProblem(problem);

        // Verify that a problem was added.
        assertThat("Problems list should contain exactly one entry after reporting",
                context.getProblems(), hasSize(1));

        ConfigValidationException.Problem recorded = context.getProblems().get(0);
        // The Problem stores the string representation of the exception.
        assertEquals("Problem message should match the exception's toString()", problem.toString(),
                recorded.getMessage());
    }
}
