package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;
import java.util.List;
import java.lang.reflect.Method;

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

        // Helper reflection methods to read the wrapper fields
        Method getInterceptorMethod = null;
        Method getPriorityMethod = null;
        for (Object wrapper : interceptors) {
            Class<?> wrapperClass = wrapper.getClass();

            // Lazily locate the accessor methods (they are the same for all wrappers)
            if (getInterceptorMethod == null) {
                getInterceptorMethod = wrapperClass.getMethod("getInterceptor");
                getPriorityMethod = wrapperClass.getMethod("getPriority");
            }

            Object interceptor = getInterceptorMethod.invoke(wrapper);
            int priority = (int) getPriorityMethod.invoke(wrapper);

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
}
