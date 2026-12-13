package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigMappingContext_reportProblem_9_STest {

    @Test
    public void testReportProblem() throws Exception {
        // Create an instance of ConfigMappingContext via reflection (uses the no‑arg constructor if present)
        Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ConfigMappingContext context = ctor.newInstance();

        // Prepare a RuntimeException to report
        RuntimeException problem = new IllegalArgumentException("test problem");

        // Invoke the method under test
        context.reportProblem(problem);

        // Access the private 'problems' field that stores reported problems
        Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigValidationException.Problem> problems = (List<ConfigValidationException.Problem>) problemsField.get(context);

        // Verify that exactly one problem was recorded
        assertEquals("Exactly one problem should be recorded", 1, problems.size());

        // Verify that the recorded problem wraps the original exception
        ConfigValidationException.Problem recorded = problems.get(0);
        Method getCause = recorded.getClass().getMethod("getCause");
        Throwable cause = (Throwable) getCause.invoke(recorded);
        assertSame("The recorded problem should wrap the original exception", problem, cause);
    }
}
