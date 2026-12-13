package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContext_reportProblem_7_STest {

    @Test
    public void testReportProblem() throws Exception {
        // Arrange – create a context with mocked collaborators
        ConfigMapping mapping = Mockito.mock(ConfigMapping.class);
        Config config = Mockito.mock(Config.class);
        NamingStrategy namingStrategy = Mockito.mock(NamingStrategy.class);

        ConfigMappingContext context = new ConfigMappingContext(mapping, config, namingStrategy);

        // Act – report a problem
        IllegalArgumentException problem = new IllegalArgumentException("boom");
        context.reportProblem(problem);

        // Assert – the problem is stored inside the context
        // The internal list of problems is private; we reach it via reflection.
        Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Problem> problems = (List<Problem>) problemsField.get(context);

        assertThat("Exactly one problem should be recorded", problems, hasSize(1));
        Problem recorded = problems.get(0);
        assertEquals("Problem message must match the exception message", "boom", recorded.getMessage());

        // If the implementation stores the original exception, verify it via reflection.
        // This part is optional – it will simply be ignored if the field does not exist.
        try {
            Field causeField = recorded.getClass().getDeclaredField("cause");
            causeField.setAccessible(true);
            Throwable cause = (Throwable) causeField.get(recorded);
            assertSame("Problem cause must be the original exception", problem, cause);
        } catch (NoSuchFieldException ignored) {
            // The implementation does not expose the cause; the test still passes.
        }
    }
}
