package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getDefaultInterceptors_15_STest {

    @Test
    public void testGetDefaultInterceptors() throws Exception {
        // Create a builder and obtain the default interceptors list
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<?> interceptors = builder.getDefaultInterceptors();

        // The list must be non‑null and contain at least one element
        assertNotNull("Default interceptors list must not be null", interceptors);
        assertFalse("Default interceptors list must not be empty", interceptors.isEmpty());

        // Iterate over the wrapper objects (they are usually SmallRyeConfigBuilder.InterceptorWithPriority)
        for (Object wrapper : interceptors) {
            Class<?> wrapperClass = wrapper.getClass();

            // Try to obtain the interceptor and priority via fields (the wrapper does not expose getters)
            Field interceptorField = getField(wrapperClass, "interceptor");
            Field priorityField = getField(wrapperClass, "priority");

            interceptorField.setAccessible(true);
            priorityField.setAccessible(true);

            Object interceptor = interceptorField.get(wrapper);
            int priority = (int) priorityField.get(wrapper);

            // Every priority should be a non‑negative integer
            assertTrue("Interceptor priority must be non‑negative", priority >= 0);

            // Verify that the default set contains the profile interceptor (or its factory)
            if (interceptor instanceof ProfileConfigSourceInterceptor ||
                (interceptor instanceof ConfigSourceInterceptorFactory &&
                 interceptor.getClass().getSimpleName().contains("ProfileConfigSourceInterceptor"))) {
                // Success – we found the expected interceptor
                return;
            }
        }

        fail("Default interceptors should contain a ProfileConfigSourceInterceptor (or its factory)");
    }

    /**
     * Helper that looks for a declared field with the given name. If it is not found in the
     * current class, the search continues in the superclass hierarchy.
     */
    private static Field getField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz.getName());
    }
}
