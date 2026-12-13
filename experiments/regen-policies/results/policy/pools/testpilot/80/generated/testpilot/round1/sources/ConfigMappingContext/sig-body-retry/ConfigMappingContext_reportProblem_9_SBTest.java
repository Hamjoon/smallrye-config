package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests the {@code reportProblem(RuntimeException)} method of {@link ConfigMappingContext}.
 */
public class ConfigMappingContext_reportProblem_9_SBTest {

    @Test
    public void testReportProblem() {
        // Create a context – the constructor arguments are not used by the method under test,
        // so we can safely pass {@code null}.
        ConfigMappingContext context = new ConfigMappingContext(
                (SmallRyeConfig) null,
                (ConfigMapping.NamingStrategy) null,
                (ConfigMapping) null);

        // The exception that will be reported.
        RuntimeException problem = new IllegalArgumentException("invalid value");

        // Invoke the method under test.
        context.reportProblem(problem);

        // Retrieve the problems that have been collected.
        List<ConfigValidationException.Problem> problems = context.getProblems();

        // Verify that exactly one problem was added.
        assertEquals("Exactly one problem should be recorded", 1, problems.size());

        // Verify that the recorded problem contains the exception's string representation.
        ConfigValidationException.Problem recorded = problems.get(0);
        assertEquals("The problem message should match the exception's toString()",
                problem.toString(),
                recorded.getMessage());
    }
}
