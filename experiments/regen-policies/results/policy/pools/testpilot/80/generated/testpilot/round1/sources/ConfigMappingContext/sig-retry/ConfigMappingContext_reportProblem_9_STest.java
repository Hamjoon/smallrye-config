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

    /**
     * Creates an instance of {@link ConfigMappingContext} using the first available constructor.
     * If the constructor has primitive parameters, sensible default values are supplied.
     */
    private ConfigMappingContext createContextInstance() throws Exception {
        Constructor<?>[] constructors = ConfigMappingContext.class.getDeclaredConstructors();
        assertTrue("ConfigMappingContext should have at least one constructor", constructors.length > 0);

        Constructor<?> ctor = constructors[0];
        ctor.setAccessible(true);

        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> p = paramTypes[i];
            if (!p.isPrimitive()) {
                args[i] = null;
            } else if (p == boolean.class) {
                args[i] = false;
            } else if (p == byte.class) {
                args[i] = (byte) 0;
            } else if (p == short.class) {
                args[i] = (short) 0;
            } else if (p == int.class) {
                args[i] = 0;
            } else if (p == long.class) {
                args[i] = 0L;
            } else if (p == float.class) {
                args[i] = 0f;
            } else if (p == double.class) {
                args[i] = 0d;
            } else if (p == char.class) {
                args[i] = '\0';
            } else {
                // Should never happen, but keep compiler happy
                args[i] = null;
            }
        }

        @SuppressWarnings("unchecked")
        ConfigMappingContext instance = (ConfigMappingContext) ctor.newInstance(args);
        return instance;
    }

    @Test
    public void testReportProblem() throws Exception {
        // Obtain a ConfigMappingContext instance via reflection (using any available constructor)
        ConfigMappingContext context = createContextInstance();

        // Prepare a RuntimeException to report
        RuntimeException problem = new IllegalArgumentException("test problem");

        // Invoke the method under test
        context.reportProblem(problem);

        // Access the private 'problems' field that stores reported problems
        Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigValidationException.Problem> problems =
                (List<ConfigValidationException.Problem>) problemsField.get(context);

        // Verify that exactly one problem was recorded
        assertEquals("Exactly one problem should be recorded", 1, problems.size());

        // Verify that the recorded problem wraps the original exception
        ConfigValidationException.Problem recorded = problems.get(0);
        Method getCause = recorded.getClass().getMethod("getCause");
        Throwable cause = (Throwable) getCause.invoke(recorded);
        assertSame("The recorded problem should wrap the original exception", problem, cause);
    }
}
