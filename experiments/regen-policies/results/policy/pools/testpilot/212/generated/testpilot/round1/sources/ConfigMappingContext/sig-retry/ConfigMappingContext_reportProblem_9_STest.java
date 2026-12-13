package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigMappingContext_reportProblem_9_STest {

    @Test
    public void testReportProblem() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a ConfigMappingContext instance via reflection.
        //    The constructor is package‑private in the library, so we need
        //    to make it accessible.
        // -----------------------------------------------------------------
        Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class
                .getDeclaredConstructor();
        ctor.setAccessible(true);
        ConfigMappingContext context = ctor.newInstance();

        // -----------------------------------------------------------------
        // 2. Prepare a RuntimeException that will be reported.
        // -----------------------------------------------------------------
        RuntimeException problem = new RuntimeException("test problem");

        // -----------------------------------------------------------------
        // 3. Call the method under test.
        // -----------------------------------------------------------------
        context.reportProblem(problem);

        // -----------------------------------------------------------------
        // 4. Verify that the problem has been recorded inside the context.
        //    The internal list is a private field named "problems" of type
        //    List<ConfigValidationException.Problem>.  We access it via
        //    reflection and inspect its contents.
        // -----------------------------------------------------------------
        Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Problem> problems = (List<Problem>) problemsField.get(context);

        assertNotNull("The internal problems list must not be null", problems);
        assertEquals("Exactly one problem should have been recorded", 1, problems.size());

        Problem recorded = problems.get(0);
        assertEquals("The recorded problem must contain the original message",
                problem.getMessage(), recorded.getMessage());

        // The Problem class does not expose a getCause() method in the
        // version used for the test, so we obtain the cause via reflection.
        Field causeField = recorded.getClass().getDeclaredField("cause");
        causeField.setAccessible(true);
        Throwable recordedCause = (Throwable) causeField.get(recorded);
        assertSame("The recorded problem must wrap the original exception",
                problem, recordedCause);
    }
}
