package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link ConfigMappingContext#getProblems()}.
 */
public class ConfigMappingContext_getProblems_8_SBTest {

    @Test
    public void testGetProblems() {
        // Arrange – create a real ConfigMappingContext with mocked collaborators
        ConfigMapping configMapping = Mockito.mock(ConfigMapping.class);
        Config config = Mockito.mock(Config.class);
        ConfigMappingContext context = new ConfigMappingContext(configMapping, config);

        // Create a couple of problems and add them to the context
        ConfigValidationException.Problem problem1 =
                new ConfigValidationException.Problem("first problem", "first.prop");
        ConfigValidationException.Problem problem2 =
                new ConfigValidationException.Problem("second problem", "second.prop");

        context.addProblem(problem1);
        context.addProblem(problem2);

        // Act – retrieve the problems list
        List<ConfigValidationException.Problem> problems = context.getProblems();

        // Assert – the list contains exactly the two problems we added
        assertNotNull("Problems list should not be null", problems);
        assertEquals("Problems list should contain exactly 2 elements", 2, problems.size());
        assertThat("Problems list should contain the added problems",
                problems, Matchers.containsInAnyOrder(problem1, problem2));
    }
}
