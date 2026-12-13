package io.smallrye.config;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigMappingContext_getProblems_8_SBTest {

    @Test
    public void testGetProblems() throws Exception {
        // Create a fresh ConfigMappingContext instance.
        ConfigMappingContext context = new ConfigMappingContext();

        // Load the inner Problem class via reflection (it is not public).
        Class<?> problemClass = Class.forName("io.smallrye.config.ConfigMappingContext$Problem");

        // Obtain the (String message, String location) constructor and instantiate a problem.
        Constructor<?> ctor = problemClass.getDeclaredConstructor(String.class, String.class);
        ctor.setAccessible(true);
        Object problem = ctor.newInstance("test message", "test location");

        // Try to add the problem via a public addProblem method if it exists.
        // If the method does not exist we fall back to setting the private field directly.
        try {
            Method addMethod = ConfigMappingContext.class.getMethod("addProblem", problemClass);
            addMethod.invoke(context, problem);
        } catch (NoSuchMethodException ignored) {
            // No public addProblem – manipulate the internal list directly.
            Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
            problemsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Object> list = (List<Object>) problemsField.get(context);
            if (list == null) {
                list = new ArrayList<>();
                problemsField.set(context, list);
            }
            list.add(problem);
        }

        // Retrieve the problems and verify the result.
        List<?> problems = context.getProblems();

        assertNotNull("The problems list should never be null", problems);
        assertEquals("Exactly one problem should be present", 1, problems.size());
        assertSame("The stored problem should be the one we added", problem, problems.get(0));
    }
}
