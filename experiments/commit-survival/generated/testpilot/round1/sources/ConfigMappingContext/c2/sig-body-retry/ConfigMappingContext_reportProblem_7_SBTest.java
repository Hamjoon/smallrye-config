package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigMappingContext_reportProblem_7_SBTest {

    @Test
    public void testReportProblem() throws Exception {
        // Arrange – create a context with dummy collaborators
        ConfigMapping configMapping = Mockito.mock(ConfigMapping.class);
        Config config = Mockito.mock(Config.class);
        ConfigMapping.NamingStrategy namingStrategy = ConfigMapping.NamingStrategy.KEBAB_CASE;

        ConfigMappingContext context = new ConfigMappingContext(configMapping, config, namingStrategy);

        // Act – report a problem
        RuntimeException problem = new IllegalArgumentException("boom");
        context.reportProblem(problem);

        // Assert – the problem list now contains a single Problem with the expected message
        Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> problems = (List<Object>) problemsField.get(context);
        assertEquals("Exactly one problem should have been recorded", 1, problems.size());

        Object recordedProblem = problems.get(0);
        assertTrue("Recorded element must be a ConfigValidationException.Problem",
                recordedProblem instanceof ConfigValidationException.Problem);

        // The Problem class stores the message; retrieve it via its public accessor
        Method getMessage = recordedProblem.getClass().getMethod("getMessage");
        String message = (String) getMessage.invoke(recordedProblem);

        // The stored message should match the original exception's message
        assertEquals("The stored message must match the exception's message", problem.getMessage(), message);
    }
}
