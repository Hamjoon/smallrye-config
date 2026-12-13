package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContext_getProblems_10_SBTest {

    @Test
    public void testGetProblems() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a ConfigMappingContext instance via reflection.
        //    The class does not expose a public constructor, so we use
        //    the default (no‑arg) constructor and make it accessible.
        // -----------------------------------------------------------------
        Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class
                .getDeclaredConstructor();
        ctor.setAccessible(true);
        ConfigMappingContext context = ctor.newInstance();

        // -----------------------------------------------------------------
        // 2. Build a single Problem instance that we will inject into the
        //    private 'problems' field of the context.
        // -----------------------------------------------------------------
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem(
                "Invalid configuration value",
                "my.prop",
                "bad-value"
        );

        List<ConfigValidationException.Problem> problemList = Collections.singletonList(problem);

        // -----------------------------------------------------------------
        // 3. Inject the list into the private 'problems' field.
        // -----------------------------------------------------------------
        Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        problemsField.set(context, problemList);

        // -----------------------------------------------------------------
        // 4. Invoke getProblems() and verify that it returns the exact list we
        //    injected.
        // -----------------------------------------------------------------
        List<ConfigValidationException.Problem> returned = context.getProblems();

        // The returned list should be the same instance we set.
        assertSame("The returned list should be the same instance that was injected",
                problemList, returned);

        // It should contain exactly one problem with the expected values.
        assertThat(returned, hasSize(1));
        ConfigValidationException.Problem returnedProblem = returned.get(0);
        assertEquals("Invalid configuration value", returnedProblem.getMessage());
        assertEquals("my.prop", returnedProblem.getPropertyName());
        assertEquals("bad-value", returnedProblem.getPropertyValue());

        // Also verify Hamcrest matcher works as expected.
        assertThat(returned, contains(problem));
    }
}
