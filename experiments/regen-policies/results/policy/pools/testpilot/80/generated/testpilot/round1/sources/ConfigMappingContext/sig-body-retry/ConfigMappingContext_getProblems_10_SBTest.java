package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContext_getProblems_10_SBTest {

    @Test
    public void testGetProblems() {
        // Prepare a list with a mocked problem instance (using Object because the inner
        // class Problem is not publicly accessible)
        List<Object> expectedProblems = new ArrayList<>();
        Object mockProblem = Mockito.mock(Object.class);
        expectedProblems.add(mockProblem);

        // Instantiate ConfigMappingContext via reflection (no‑arg constructor)
        ConfigMappingContext context;
        try {
            Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            context = ctor.newInstance();

            // Inject the prepared list into the private 'problems' field
            Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
            problemsField.setAccessible(true);
            problemsField.set(context, expectedProblems);
        } catch (Exception e) {
            fail("Failed to create or initialise ConfigMappingContext: " + e);
            return; // unreachable, but keeps the compiler happy
        }

        // Invoke the method under test
        List<?> actualProblems = context.getProblems();

        // Verify that the returned list is the same instance we injected
        assertSame("getProblems should return the internal list instance", expectedProblems, actualProblems);
        // Verify the content of the list
        assertThat(actualProblems, hasSize(1));
        assertSame("The problem instance should be the one we added", mockProblem, actualProblems.get(0));
    }
}
