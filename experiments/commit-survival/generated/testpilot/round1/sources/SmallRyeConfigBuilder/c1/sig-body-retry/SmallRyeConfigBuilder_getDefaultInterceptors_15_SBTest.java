package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.OptionalInt;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultInterceptors_15_SBTest {

    // The MicroProfile Config Priorities class defines LIBRARY = 300.
    // We duplicate the constant here to avoid a compile‑time dependency on that class.
    private static final int LIBRARY_PRIORITY = 300;

    @Test
    public void testGetDefaultInterceptors() throws Exception {
        // Build a default builder and obtain the interceptor list
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<?> interceptors = builder.getDefaultInterceptors();

        // The method should return exactly six interceptors
        assertEquals("Expected six default interceptors", 6, interceptors.size());

        // Expected priorities in the order they are added in the source code
        int[] expectedPriorities = new int[]{
                LIBRARY_PRIORITY + 200,   // profile interceptor
                LIBRARY_PRIORITY + 199,   // relocate interceptor (LIBRARY + 200 - 1)
                LIBRARY_PRIORITY + 300,   // expression interceptor
                LIBRARY_PRIORITY + 100,   // secret‑keys interceptor
                LIBRARY_PRIORITY + 310,   // secret‑keys‑handler interceptor
                LIBRARY_PRIORITY + 250    // logging interceptor
        };

        // All elements are instances of the private inner class InterceptorWithPriority.
        // We use reflection to inspect the contained factory and its priority.
        for (int i = 0; i < interceptors.size(); i++) {
            Object interceptorWithPriority = interceptors.get(i);
            Class<?> iwpClass = interceptorWithPriority.getClass();

            // Access the private 'factory' field
            Field factoryField = iwpClass.getDeclaredField("factory");
            factoryField.setAccessible(true);
            Object factory = factoryField.get(interceptorWithPriority);
            assertNotNull("Factory should not be null", factory);
            assertTrue("Factory must implement ConfigSourceInterceptorFactory",
                    factory instanceof ConfigSourceInterceptorFactory);

            // Invoke getPriority() on the factory
            Method getPriorityMethod = factory.getClass().getMethod("getPriority");
            Object optIntObj = getPriorityMethod.invoke(factory);
            assertTrue("getPriority must return OptionalInt", optIntObj instanceof OptionalInt);
            OptionalInt optInt = (OptionalInt) optIntObj;
            assertTrue("Priority should be present", optInt.isPresent());

            // Verify the priority matches the expected value
            assertEquals("Interceptor priority mismatch at index " + i,
                    expectedPriorities[i], optInt.getAsInt());
        }
    }
}
