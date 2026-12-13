package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingContext_getProblems_10_STest {

    @Test
    public void testGetProblems() throws Exception {
        // Create a dummy problem instance
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem(
                "Invalid configuration value", "my.prop");

        // Prepare a list containing the problem
        List<ConfigValidationException.Problem> problemList = Collections.singletonList(problem);

        // Use reflection to instantiate ConfigMappingContext with the problem list.
        // The constructor that accepts a List<Problem> is package‑private in the library,
        // so we make it accessible for the purpose of this test.
        Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class
                .getDeclaredConstructor(List.class);
        ctor.setAccessible(true);
        ConfigMappingContext context = ctor.newInstance(problemList);

        // Verify that getProblems() returns the exact list we supplied
        List<ConfigValidationException.Problem> retrieved = context.getProblems();
        assertNotNull("Problems list should not be null", retrieved);
        assertEquals("Problems list size should be 1", 1, retrieved.size());
        assertSame("The problem instance should be the same as the one supplied", problem, retrieved.get(0));
    }
}
