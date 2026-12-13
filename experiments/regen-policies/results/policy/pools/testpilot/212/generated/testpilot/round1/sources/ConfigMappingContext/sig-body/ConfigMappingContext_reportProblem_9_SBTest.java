package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config._private.ConfigMessages;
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
        // Mock all collaborators required by the constructor.
        ConfigMappingLoader loader = Mockito.mock(ConfigMappingLoader.class);
        ConfigMapping mapping = Mockito.mock(ConfigMapping.class);
        ConfigMapping.NamingStrategy namingStrategy = Mockito.mock(ConfigMapping.NamingStrategy.class);
        ConfigMappings.ConfigClass configClass = Mockito.mock(ConfigMappings.ConfigClass.class);
        SmallRyeConfigBuilder.MappingBuilder mappingBuilder = Mockito.mock(SmallRyeConfigBuilder.MappingBuilder.class);
        ConfigMessages messages = Mockito.mock(ConfigMessages.class);

        // Create the context under test.
        ConfigMappingContext context = new ConfigMappingContext(
                loader,
                mapping,
                namingStrategy,
                configClass,
                mappingBuilder,
                messages
        );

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
