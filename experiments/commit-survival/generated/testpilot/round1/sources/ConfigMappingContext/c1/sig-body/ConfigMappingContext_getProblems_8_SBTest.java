package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingContext.Problem;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigMappingContext_getProblems_8_SBTest {

    @Test
    public void testGetProblems() throws Exception {
        // Create a fresh ConfigMappingContext instance.
        // The class provides a public no‑arg constructor in the current SmallRye Config version.
        ConfigMappingContext context = new ConfigMappingContext();

        // Create a problem instance – the constructor (String message, String location) exists.
        Problem problem = new Problem("test message", "test location");

        // Try to add the problem via a public addProblem method if it exists.
        // If the method does not exist we fall back to setting the private field directly.
        try {
            Method addMethod = ConfigMappingContext.class.getMethod("addProblem", Problem.class);
            addMethod.invoke(context, problem);
        } catch (NoSuchMethodException ignored) {
            // No public addProblem – manipulate the internal list directly.
            Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
            problemsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Problem> list = (List<Problem>) problemsField.get(context);
            if (list == null) {
                list = new ArrayList<>();
                problemsField.set(context, list);
            }
            list.add(problem);
        }

        // Retrieve the problems and verify the result.
        List<Problem> problems = context.getProblems();

        assertNotNull("The problems list should never be null", problems);
        assertEquals("Exactly one problem should be present", 1, problems.size());
        assertEquals("The stored problem should be the one we added", problem, problems.get(0));
    }
}
